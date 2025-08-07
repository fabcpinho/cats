package com.example.cats.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cats.data.database.entity.CatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatDao {

    @Query("SELECT * FROM cats ORDER BY cachedAt DESC")
    fun getAllCats(): Flow<List<CatEntity>>

    @Query("SELECT * FROM cats WHERE id = :catId")
    suspend fun getCatById(catId: String): CatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCats(cats: List<CatEntity>)

    @Query("DELETE FROM cats")
    suspend fun deleteAllCats()

    @Query("SELECT COUNT(*) FROM cats")
    suspend fun getCatsCount(): Int

    @Query("DELETE FROM cats WHERE cachedAt < :timestamp")
    suspend fun deleteOldCats(timestamp: Long)
}
