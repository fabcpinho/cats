package com.example.cats.data.datasource.local

import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.dao.FavoriteDao
import com.example.cats.data.database.entity.FavoriteEntity
import com.example.cats.data.database.entity.toEntity
import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CatsLocalDataSource(
    private val catDao: CatDao,
    private val favoriteDao: FavoriteDao
) {
    fun getAllCats(): Flow<List<CatModel>> =
        catDao.getAllCatsWithFavorite().map { list ->
            list.map { (cat, _) ->
                CatModel(
                    id = cat.id,
                    url = cat.url,
                    width = cat.width,
                    height = cat.height,
                    breeds = cat.breeds,
                    categories = emptyList()
                )
            }
        }

    suspend fun cacheCats(cats: List<CatModel>) {
        val entities = cats.map { cat -> cat.toEntity() }
        catDao.insertCats(entities)
    }

    suspend fun clearCache() {
        catDao.deleteAllCats()
    }

    suspend fun upsertFavorite(favoriteId: Int, imageId: String, subId: String?) {
        favoriteDao.upsertFavorite(FavoriteEntity(favoriteId, imageId, subId))
    }

    suspend fun getFavoriteIdForImage(imageId: String): Int? {
        return favoriteDao.getFavoriteIdForImage(imageId)
    }

    fun observeAllFavoriteImageIds(): Flow<List<String>> {
        return favoriteDao.getAllFavorites().map { list -> list.map { it.imageId } }
    }

    suspend fun getFavoriteIdForImageId(favoriteId: Int): String? {
        return favoriteDao.getImageIdForFavorite(favoriteId)
    }

    // View handles favorite mapping; no-op snapshot
    suspend fun applyFavoritesSnapshot(imageIds: List<String>) {}

    suspend fun removeFavorite(favoriteId: Int) {
        favoriteDao.getImageIdForFavorite(favoriteId)
        favoriteDao.deleteFavorite(favoriteId)
        // No direct flag update needed; view will reflect removal
    }
}