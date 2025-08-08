package com.example.cats.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cats.data.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :favoriteId")
    suspend fun deleteFavorite(favoriteId: Int)

    @Query("SELECT id FROM favorites WHERE imageId = :imageId LIMIT 1")
    suspend fun getFavoriteIdForImage(imageId: String): Int?

    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT imageId FROM favorites WHERE id = :favoriteId LIMIT 1")
    suspend fun getImageIdForFavorite(favoriteId: Int): String?
}


