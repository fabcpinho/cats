package com.example.cats.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cats.data.database.entity.CatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatDao {

    @Query("SELECT * FROM cats ORDER BY timestamp ASC")
    fun getAllCats(): Flow<List<CatEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCats(cats: List<CatEntity>)

    @Query("DELETE FROM cats")
    suspend fun deleteAllCats()

    @Query("DELETE FROM cats WHERE timestamp < :timestamp")
    suspend fun deleteOldCats(timestamp: Long)

    @Query("UPDATE cats SET isFavorite = :isFavorite WHERE id = :imageId")
    suspend fun updateFavoriteFlag(imageId: String, isFavorite: Boolean)

    @Query("UPDATE cats SET isFavorite = 0")
    suspend fun clearFavoriteFlags()

    @Query("UPDATE cats SET isFavorite = 1 WHERE id IN (:imageIds)")
    suspend fun setFavoriteFlags(imageIds: List<String>)
}
