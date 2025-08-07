package com.example.cats.data.repository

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
        limit: Int = 20,
        page: Int = 0,
        forceRefresh: Boolean = false
    ): Flow<Result<List<CatModel>>> = flow {
        try {
            if (!forceRefresh) {
                val cachedCats = localDataSource.getAllCats().first()
                if (cachedCats.isNotEmpty()) {
                    emit(Result.success(cachedCats))
                }
            }

            val response = remoteDataSource.searchCats(limit, page)

            if (response.isSuccessful) {
                val freshCats = response.body() ?: emptyList()

                if (page == 0) {
                    localDataSource.clearCache()
                }
                localDataSource.cacheCats(freshCats)

                emit(Result.success(freshCats))
            } else {
                val cachedCats = localDataSource.getAllCats().first()
                if (cachedCats.isNotEmpty()) {
                    emit(Result.success(cachedCats))
                } else {
                    emit(Result.failure(Exception("Network error: ${response.code()}")))
                }
            }
        } catch (e: Exception) {
            try {
                val cachedCats = localDataSource.getAllCats().first()
                if (cachedCats.isNotEmpty()) {
                    emit(Result.success(cachedCats))
                } else {
                    emit(Result.failure(e))
                }
            } catch (cacheError: Exception) {
                emit(Result.failure(e))
            }
        }
    }

    suspend fun getCatById(catId: String): CatModel? {
        return localDataSource.getCatById(catId)
    }

    suspend fun getCatsWithBreeds(
        limit: Int = 20,
        page: Int = 0
    ): Result<List<CatModel>> {
        return try {
            val response = remoteDataSource.getCatsWithBreeds(limit, page)
            if (response.isSuccessful) {
                val cats = response.body() ?: emptyList()
                Result.success(cats)
            } else {
                Result.failure(Exception("Failed to fetch cats with breeds: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBreeds(
        limit: Int = 20,
        page: Int = 0
    ): Result<List<CatModel>> {
        return try {
            val response = remoteDataSource.getBreeds(limit, page)
            if (response.isSuccessful) {
                val breeds = response.body() ?: emptyList()
                Result.success(breeds)
            } else {
                Result.failure(Exception("Failed to fetch breeds: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}