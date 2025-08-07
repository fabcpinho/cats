package com.example.cats.data.datasource.local

import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.entity.toEntity
import com.example.cats.data.database.entity.toModel
import com.example.cats.data.model.CatModel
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
        val entities = cats.map { it.toEntity() }
        catDao.insertCats(entities)
    }

    suspend fun clearCache() {
        catDao.deleteAllCats()
    }

    suspend fun getCatsCount(): Int {
        return catDao.getCatsCount()
    }

    suspend fun cleanOldCache(daysOld: Int = 1) {
        val cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
        catDao.deleteOldCats(cutoffTime)
    }
}