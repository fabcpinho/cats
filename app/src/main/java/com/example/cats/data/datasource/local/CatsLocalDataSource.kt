package com.example.cats.data.datasource.local

import android.util.Log
import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.entity.toEntity
import com.example.cats.data.database.entity.toModel
import com.example.cats.data.model.CatModel
import com.example.cats.utils.Constants.CATS_TAG
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CatsLocalDataSource(
    private val catDao: CatDao
) {
    fun getAllCats(): Flow<List<CatModel>> {
        return catDao.getAllCats().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getCatById(catId: String): CatModel? {
        return catDao.getCatById(catId)?.toModel()
    }

    suspend fun cacheCats(cats: List<CatModel>) {
        val entities = cats.map { cat -> cat.toEntity() }
        catDao.insertCats(entities)
    }

    suspend fun clearCache() {
        Log.d(CATS_TAG, "🗑️ LOCAL: Clearing all cached cats")
        catDao.deleteAllCats()
    }

    suspend fun getCatsCount(): Int {
        val count = catDao.getCatsCount()
        Log.d(CATS_TAG, "📱 LOCAL: Total cached cats: $count")
        return count
    }
}