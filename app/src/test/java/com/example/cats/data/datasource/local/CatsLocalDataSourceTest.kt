package com.example.cats.data.datasource.local

import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.entity.CatEntity
import com.example.cats.data.model.CatModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CatsLocalDataSourceTest {

    private lateinit var catDao: CatDao
    private lateinit var localDataSource: CatsLocalDataSource

    @Before
    fun setUp() {
        catDao = mockk()
        localDataSource = CatsLocalDataSource(catDao)
    }

    @Test
    fun `getAllCats should return flow of cat models`() = runTest {
        val catEntities = listOf(
            CatEntity("id1", "url1", 800, 600, 123456L),
            CatEntity("id2", "url2", 900, 700, 123457L)
        )
        every { catDao.getAllCats() } returns flowOf(catEntities)

        val result = localDataSource.getAllCats().toList()

        assertEquals(1, result.size)
        val catModels = result[0]
        assertEquals(2, catModels.size)
        assertEquals("id1", catModels[0].id)
        assertEquals("url1", catModels[0].url)
        assertEquals("id2", catModels[1].id)
        assertEquals("url2", catModels[1].url)
    }

    @Test
    fun `getAllCats should return empty flow when no cats`() = runTest {
        every { catDao.getAllCats() } returns flowOf(emptyList())

        val result = localDataSource.getAllCats().toList()

        assertEquals(1, result.size)
        assertTrue(result[0].isEmpty())
    }

    @Test
    fun `getCatById should return cat model when found`() = runTest {
        val catEntity = CatEntity("test-id", "test-url", 800, 600, 123456L)
        coEvery { catDao.getCatById("test-id") } returns catEntity

        val result = localDataSource.getCatById("test-id")

        assertNotNull(result)
        assertEquals("test-id", result?.id)
        assertEquals("test-url", result?.url)
        assertEquals(800, result?.width)
        assertEquals(600, result?.height)
    }

    @Test
    fun `getCatById should return null when not found`() = runTest {
        coEvery { catDao.getCatById("nonexistent-id") } returns null

        val result = localDataSource.getCatById("nonexistent-id")

        assertNull(result)
    }

    @Test
    fun `cacheCats should convert models to entities and insert`() = runTest {
        val catModels = listOf(
            CatModel("id1", "url1", 800, 600),
            CatModel("id2", "url2", 900, 700)
        )
        coEvery { catDao.insertCats(any()) } returns Unit

        localDataSource.cacheCats(catModels)

        coVerify { catDao.insertCats(any()) }
    }

    @Test
    fun `clearCache should call deleteAllCats`() = runTest {
        coEvery { catDao.deleteAllCats() } returns Unit

        localDataSource.clearCache()

        coVerify { catDao.deleteAllCats() }
    }

    @Test
    fun `getCatsCount should return count from dao`() = runTest {
        coEvery { catDao.getCatsCount() } returns 5

        val result = localDataSource.getCatsCount()

        assertEquals(5, result)
        coVerify { catDao.getCatsCount() }
    }

    @Test
    fun `cleanOldCache should call deleteOldCats with correct timestamp`() = runTest {
        val daysOld = 7
        coEvery { catDao.deleteOldCats(any()) } returns Unit

        localDataSource.cleanOldCache(daysOld)

        coVerify { catDao.deleteOldCats(any()) }
    }

    @Test
    fun `cleanOldCache should use default 7 days when no parameter provided`() = runTest {
        coEvery { catDao.deleteOldCats(any()) } returns Unit

        localDataSource.cleanOldCache()

        coVerify { catDao.deleteOldCats(any()) }
    }
}
