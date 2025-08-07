package com.example.cats.data.repository

import app.cash.turbine.test
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.model.CatModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class CatsRepositoryTest {

    private lateinit var localDataSource: CatsLocalDataSource
    private lateinit var remoteDataSource: CatsRemoteDataSource
    private lateinit var repository: CatsRepository

    private val sampleCats = listOf(
        CatModel("id1", "url1", 800, 600),
        CatModel("id2", "url2", 900, 700)
    )

    @Before
    fun setUp() {
        localDataSource = mockk()
        remoteDataSource = mockk()
        repository = CatsRepository(localDataSource, remoteDataSource)
    }

    @Test
    fun `getCats should emit cached data first when not forcing refresh`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(sampleCats)
        coEvery { remoteDataSource.searchCats(any(), any(), any()) } returns Response.success(
            sampleCats
        )
        coEvery { localDataSource.clearCache() } returns Unit
        coEvery { localDataSource.cacheCats(any()) } returns Unit

        repository.getCats(limit = 10, page = 0, forceRefresh = false).test {
            val firstEmission = awaitItem()
            assertTrue(firstEmission.isSuccess)
            assertEquals(2, firstEmission.getOrNull()?.size)

            val secondEmission = awaitItem()
            assertTrue(secondEmission.isSuccess)
            assertEquals(2, secondEmission.getOrNull()?.size)

            awaitComplete()
        }

        coVerify { localDataSource.clearCache() }
        coVerify { localDataSource.cacheCats(sampleCats) }
    }

    @Test
    fun `getCats should skip cached data when forcing refresh`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(sampleCats)
        coEvery { remoteDataSource.searchCats(any(), any(), any()) } returns Response.success(
            sampleCats
        )
        coEvery { localDataSource.clearCache() } returns Unit
        coEvery { localDataSource.cacheCats(any()) } returns Unit

        repository.getCats(limit = 10, page = 0, forceRefresh = true).test {
            val emission = awaitItem()
            assertTrue(emission.isSuccess)
            assertEquals(2, emission.getOrNull()?.size)

            awaitComplete()
        }

        coVerify(exactly = 0) { localDataSource.getAllCats() }
        coVerify { remoteDataSource.searchCats(10, 0, false) }
    }

    @Test
    fun `getCats should return cached data when API call fails`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(sampleCats)
        coEvery { remoteDataSource.searchCats(any(), any(), any()) } returns
                Response.error(500, "Server Error".toResponseBody())

        repository.getCats().test {
            val firstEmission = awaitItem()
            assertTrue(firstEmission.isSuccess)
            assertEquals(2, firstEmission.getOrNull()?.size)

            val secondEmission = awaitItem()
            assertTrue(secondEmission.isSuccess)
            assertEquals(2, secondEmission.getOrNull()?.size)

            awaitComplete()
        }
    }

    @Test
    fun `getCats should return error when API fails and no cached data`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(emptyList())
        coEvery { remoteDataSource.searchCats(any(), any(), any()) } returns
                Response.error(404, "Not Found".toResponseBody())

        repository.getCats().test {
            val emission = awaitItem()
            assertTrue(emission.isFailure)
            assertTrue(emission.exceptionOrNull()?.message?.contains("Network error") == true)

            awaitComplete()
        }
    }

    @Test
    fun `getCats should return cached data when network exception occurs`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(sampleCats)
        coEvery {
            remoteDataSource.searchCats(
                any(),
                any(),
                any()
            )
        } throws IOException("Network error")

        repository.getCats().test {
            val firstEmission = awaitItem()
            assertTrue(firstEmission.isSuccess)
            assertEquals(2, firstEmission.getOrNull()?.size)

            val secondEmission = awaitItem()
            assertTrue(secondEmission.isSuccess)
            assertEquals(2, secondEmission.getOrNull()?.size)

            awaitComplete()
        }
    }

    @Test
    fun `getCats should return error when network exception and no cached data`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(emptyList())
        coEvery {
            remoteDataSource.searchCats(
                any(),
                any(),
                any()
            )
        } throws IOException("Network error")

        repository.getCats().test {
            val emission = awaitItem()
            assertTrue(emission.isFailure)
            assertTrue(emission.exceptionOrNull() is IOException)

            awaitComplete()
        }
    }

    @Test
    fun `getCats should not clear cache when page is not 0`() = runTest {
        every { localDataSource.getAllCats() } returns flowOf(sampleCats)
        coEvery { remoteDataSource.searchCats(any(), any(), any()) } returns Response.success(
            sampleCats
        )
        coEvery { localDataSource.cacheCats(any()) } returns Unit

        repository.getCats(page = 1).test {
            awaitItem()
            awaitItem()
            awaitComplete()
        }

        coVerify(exactly = 0) { localDataSource.clearCache() }
        coVerify { localDataSource.cacheCats(sampleCats) }
    }

    @Test
    fun `getCatById should return cat from local source`() = runTest {
        val expectedCat = sampleCats[0]
        coEvery { localDataSource.getCatById("id1") } returns expectedCat

        val result = repository.getCatById("id1")

        assertEquals(expectedCat, result)
        coVerify { localDataSource.getCatById("id1") }
    }

    @Test
    fun `getCatById should return null when not found`() = runTest {
        coEvery { localDataSource.getCatById("nonexistent") } returns null

        val result = repository.getCatById("nonexistent")

        assertNull(result)
    }

    @Test
    fun `getCatsWithBreeds should return success when API succeeds`() = runTest {
        coEvery { remoteDataSource.getCatsWithBreeds(any(), any()) } returns Response.success(
            sampleCats
        )

        val result = repository.getCatsWithBreeds(limit = 15, page = 1)

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        coVerify { remoteDataSource.getCatsWithBreeds(15, 1) }
    }

    @Test
    fun `getCatsWithBreeds should return failure when API fails`() = runTest {
        coEvery { remoteDataSource.getCatsWithBreeds(any(), any()) } returns
                Response.error(500, "Server Error".toResponseBody())

        val result = repository.getCatsWithBreeds()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Failed to fetch cats with breeds") == true)
    }

    @Test
    fun `getCatsWithBreeds should return failure when exception occurs`() = runTest {
        coEvery {
            remoteDataSource.getCatsWithBreeds(
                any(),
                any()
            )
        } throws IOException("Network error")

        val result = repository.getCatsWithBreeds()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `getBreeds should return success when API succeeds`() = runTest {
        coEvery { remoteDataSource.getBreeds(any(), any()) } returns Response.success(sampleCats)

        val result = repository.getBreeds(limit = 10, page = 2)

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        coVerify { remoteDataSource.getBreeds(10, 2) }
    }

    @Test
    fun `getBreeds should return failure when API fails`() = runTest {
        coEvery { remoteDataSource.getBreeds(any(), any()) } returns
                Response.error(404, "Not Found".toResponseBody())

        val result = repository.getBreeds()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Failed to fetch breeds") == true)
    }


}
