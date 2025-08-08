package com.example.cats.data.repository

import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.datasource.remote.FavoritesRemoteDataSource
import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException

class CatsRepository(
    private val localDataSource: CatsLocalDataSource,
    private val remoteDataSource: CatsRemoteDataSource,
    private val favoritesRemoteDataSource: FavoritesRemoteDataSource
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

    suspend fun addFavorite(imageId: String, subId: String?): Int {
        // Optimistic local mark on cat row
        localDataSource.setFavoriteFlag(imageId, true)
        return try {
            val resp = favoritesRemoteDataSource.addFavorite(imageId, subId)
            // Replace temporary favorite with real ID
            localDataSource.upsertFavorite(resp.id, imageId, subId)
            resp.id
        } catch (e: HttpException) {
            // Revert optimistic mark
            if (e.code() == 400) {
                val list = favoritesRemoteDataSource.listFavorites(subId)
                val existing =
                    list.firstOrNull { it.image_id == imageId && (subId == null || it.sub_id == subId) }
                if (existing != null) {
                    localDataSource.upsertFavorite(existing.id, existing.image_id, existing.sub_id)
                    existing.id
                } else {
                    localDataSource.setFavoriteFlag(imageId, false)
                    throw e
                }
            } else {
                localDataSource.setFavoriteFlag(imageId, false)
                throw e
            }
        }
    }

    suspend fun removeFavorite(favoriteId: Int) {
        // Resolve imageId for optimistic local update
        val imageId = localDataSource.getFavoriteIdForImageId(favoriteId)
        if (imageId != null) {
            localDataSource.setFavoriteFlag(imageId, false)
        }
        try {
            favoritesRemoteDataSource.deleteFavorite(favoriteId)
            // Remove favorite entry locally afterward (if exists)
            localDataSource.removeFavorite(favoriteId)
        } catch (e: HttpException) {
            // If favourite does not exist remotely (400/404), treat as success and ensure local cleanup
            if (e.code() == 400 || e.code() == 404) {
                if (imageId != null) {
                    localDataSource.setFavoriteFlag(imageId, false)
                }
                localDataSource.removeFavorite(favoriteId)
                return
            }
            // Other errors: revert local flag
            if (imageId != null) {
                localDataSource.setFavoriteFlag(imageId, true)
            }
            throw e
        } catch (e: Exception) {
            if (imageId != null) {
                localDataSource.setFavoriteFlag(imageId, true)
            }
            throw e
        }
    }

    suspend fun getFavoriteIdForImage(imageId: String): Int? {
        return localDataSource.getFavoriteIdForImage(imageId)
    }

    suspend fun syncFavorites(subId: String?) {
        try {
            val list = favoritesRemoteDataSource.listFavorites(subId)
            list.forEach { item ->
                localDataSource.upsertFavorite(
                    item.id,
                    item.image_id,
                    item.sub_id
                )
            }
            // Apply full snapshot to cat rows for offline favorite visibility
            val ids = list.map { it.image_id }
            localDataSource.applyFavoritesSnapshot(ids)
        } catch (_: HttpException) {
            // Ignore rate limit; UI should continue without fatal error
        }
    }

    fun observeFavoriteCats(): Flow<List<CatModel>> = flow {
        localDataSource.observeAllFavoriteImageIds().collect { imageIds ->
            val allCats = localDataSource.getAllCats().first()
            emit(allCats.filter { it.id in imageIds })
        }
    }
}