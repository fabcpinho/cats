package com.example.cats.data.repository

import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class CatsRepository(
    private val localDataSource: CatsLocalDataSource,
    private val remoteDataSource: CatsRemoteDataSource
) {
    fun getCats(
        page: Int = 0,
        forceRefresh: Boolean = false
    ): Flow<Result<List<CatModel>>> = flow {
        try {
            // If force refresh, clear all cache first
            if (forceRefresh) {
                localDataSource.clearCache()
            }

            // Always emit what we have locally first
            val localCats = localDataSource.getAllCats().first()
            val localCount = localCats.size

            if (localCats.isNotEmpty() && !forceRefresh) {
                emit(Result.success(localCats))
            }

            // Check if we need to fetch more data
            // If we have enough data for the requested page, skip remote fetch
            val needsRemoteFetch = shouldFetchFromRemote(page, localCount, forceRefresh)

            if (!needsRemoteFetch) {
                // If we haven't emitted yet (empty cache), emit what we have
                if (localCats.isEmpty() || forceRefresh) {
                    emit(Result.success(localCats))
                }
                return@flow
            }

            val response = remoteDataSource.searchCats(DEFAULT_LIMIT, page)

            if (response.isSuccessful) {
                val freshCats = response.body() ?: emptyList()
                if (freshCats.isNotEmpty()) {
                    // Cache new cats (duplicates will be ignored)
                    localDataSource.cacheCats(freshCats)
                }

                // Emit all cached data (including new ones)
                val allCats = localDataSource.getAllCats().first()
                emit(Result.success(allCats))
            } else {
                // On API failure, try to return what we have locally
                val existingData = localDataSource.getAllCats().first()
                if (existingData.isNotEmpty()) {
                    emit(Result.success(existingData))
                } else {
                    emit(Result.failure(Exception("Network error: ${response.code()}")))
                }
            }
        } catch (e: Exception) {
            // On exception, try to return what we have locally
            try {
                val existingData = localDataSource.getAllCats().first()
                if (existingData.isNotEmpty()) {
                    emit(Result.success(existingData))
                } else {
                    emit(Result.failure(e))
                }
            } catch (cacheError: Exception) {
                emit(Result.failure(e))
            }
        }
    }

    /**
     * Determines if we need to fetch data from remote based on page requirements.
     * Logic: If we have enough items locally to cover the requested page, skip remote fetch.
     * Required items = (page + 1) * DEFAULT_LIMIT
     * Example: page 0 needs 25 items, page 1 needs 50 items, etc.
     */
    private fun shouldFetchFromRemote(page: Int, localCount: Int, forceRefresh: Boolean): Boolean {
        if (forceRefresh) return true

        val requiredItems = (page + 1) * DEFAULT_LIMIT
        return localCount < requiredItems
    }

    suspend fun getCatById(catId: String): CatModel? {
        return localDataSource.getCatById(catId)
    }

    suspend fun getCatsCount(): Int {
        return localDataSource.getCatsCount()
    }
}