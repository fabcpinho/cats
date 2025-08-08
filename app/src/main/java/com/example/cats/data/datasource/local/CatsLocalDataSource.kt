package com.example.cats.data.datasource.local

import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.dao.FavoriteDao
import com.example.cats.data.database.entity.FavoriteEntity
import com.example.cats.data.database.entity.toEntity
import com.example.cats.data.database.entity.toModel
import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CatsLocalDataSource(
    private val catDao: CatDao,
    private val favoriteDao: FavoriteDao
) {
    fun getAllCats(): Flow<List<CatModel>> {
        return catDao.getAllCats().map { entities ->
            entities.map { it.toModel() }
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
        // Mark the corresponding cat as favorite in local DB
        catDao.updateFavoriteFlag(imageId, true)
    }

    suspend fun getFavoriteIdForImage(imageId: String): Int? {
        return favoriteDao.getFavoriteIdForImage(imageId)
    }

    fun observeAllFavoriteImageIds(): Flow<List<String>> {
        return favoriteDao.getAllFavorites().map { list -> list.map { it.imageId } }
    }

    suspend fun setFavoriteFlag(imageId: String, isFavorite: Boolean) {
        catDao.updateFavoriteFlag(imageId, isFavorite)
    }

    suspend fun getFavoriteIdForImageId(favoriteId: Int): String? {
        return favoriteDao.getImageIdForFavorite(favoriteId)
    }

    suspend fun applyFavoritesSnapshot(imageIds: List<String>) {
        catDao.clearFavoriteFlags()
        if (imageIds.isNotEmpty()) {
            catDao.setFavoriteFlags(imageIds)
        }
    }

    suspend fun removeFavorite(favoriteId: Int) {
        val imageId = favoriteDao.getImageIdForFavorite(favoriteId)
        favoriteDao.deleteFavorite(favoriteId)
        if (imageId != null) {
            catDao.updateFavoriteFlag(imageId, false)
        }
    }
}