package com.example.cats.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cats.data.database.entity.CatEntity
import com.example.cats.data.database.relations.CatAndFavorite
import kotlinx.coroutines.flow.Flow

@Dao
interface CatDao {

    @Query("SELECT * FROM cats ORDER BY timestamp ASC")
    fun getAllCatsWithFavorite(): Flow<List<CatAndFavorite>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCats(cats: List<CatEntity>)

    @Query("DELETE FROM cats")
    suspend fun deleteAllCats()

    @Query("DELETE FROM cats WHERE timestamp < :timestamp")
    suspend fun deleteOldCats(timestamp: Long)
}
