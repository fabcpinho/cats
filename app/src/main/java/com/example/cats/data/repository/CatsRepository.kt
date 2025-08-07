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
            if (forceRefresh) {
                localDataSource.clearCache()
            }

            val localCats = localDataSource.getAllCats().first()
            val localCount = localCats.size

            val needsRemoteFetch = shouldFetchFromRemote(page, localCount, forceRefresh)

            if (!needsRemoteFetch) {
                emit(Result.success(localCats))
                return@flow
            }

            val freshCats = remoteDataSource.searchCats(DEFAULT_LIMIT, page)

            if (freshCats.isNotEmpty()) {
                localDataSource.cacheCats(freshCats)
            }

            val finalCats = localDataSource.getAllCats().first()
            emit(Result.success(finalCats))
            
        } catch (e: Exception) {

            try {
                val existingData = localDataSource.getAllCats().first()
                emit(Result.success(existingData))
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
        val shouldFetch = localCount < requiredItems

        return shouldFetch
    }

    suspend fun getCatById(catId: String): CatModel? {
        return localDataSource.getCatById(catId)
    }

    suspend fun getCatsCount(): Int {
        return localDataSource.getCatsCount()
    }
}