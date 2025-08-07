package com.example.cats.data.datasource.remote

import com.example.cats.data.api.CatApi
import com.example.cats.data.config.CatsConfig
import com.example.cats.data.model.CatModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class CatsRemoteDataSourceTest {

    private lateinit var catApi: CatApi
    private lateinit var remoteDataSource: CatsRemoteDataSource

    @Before
    fun setUp() {
        catApi = mockk()
        remoteDataSource = CatsRemoteDataSource(catApi)
    }

    @Test
    fun `searchCats should return successful response with cats`() = runTest {
        val catModels = listOf(
            CatModel("id1", "url1", 800, 600),
            CatModel("id2", "url2", 900, 700)
        )
        val response = Response.success(catModels)
        coEvery {
            catApi.searchImages(
                apiKey = CatsConfig.API_KEY,
                limit = 20,
                page = 0,
                size = CatsConfig.DEFAULT_SIZE,
                mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
                format = CatsConfig.DEFAULT_FORMAT,
                order = CatsConfig.DEFAULT_ORDER,
                hasBreeds = false
            )
        } returns response

        val result = remoteDataSource.searchCats()

        assertTrue(result.isSuccessful)
        assertEquals(2, result.body()?.size)
        assertEquals("id1", result.body()?.get(0)?.id)
        assertEquals("id2", result.body()?.get(1)?.id)
    }

    @Test
    fun `searchCats should call API with custom parameters`() = runTest {
        val response = Response.success(emptyList<CatModel>())
        coEvery {
            catApi.searchImages(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns response

        remoteDataSource.searchCats(limit = 10, page = 1, hasBreeds = true)

        coVerify {
            catApi.searchImages(
                apiKey = CatsConfig.API_KEY,
                limit = 10,
                page = 1,
                size = CatsConfig.DEFAULT_SIZE,
                mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
                format = CatsConfig.DEFAULT_FORMAT,
                order = CatsConfig.DEFAULT_ORDER,
                hasBreeds = true
            )
        }
    }

    @Test
    fun `searchCats should return error response when API fails`() = runTest {
        val errorResponse = Response.error<List<CatModel>>(404, "Not Found".toResponseBody())
        coEvery {
            catApi.searchImages(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns errorResponse

        val result = remoteDataSource.searchCats()

        assertFalse(result.isSuccessful)
        assertEquals(404, result.code())
    }

    @Test
    fun `getBreeds should return successful response with breeds`() = runTest {
        val breedModels = listOf(
            CatModel("breed1", "breed-url1", 800, 600),
            CatModel("breed2", "breed-url2", 900, 700)
        )
        val response = Response.success(breedModels)
        coEvery {
            catApi.getBreeds(
                apiKey = CatsConfig.API_KEY,
                limit = 20,
                page = 0
            )
        } returns response

        val result = remoteDataSource.getBreeds()

        assertTrue(result.isSuccessful)
        assertEquals(2, result.body()?.size)
        assertEquals("breed1", result.body()?.get(0)?.id)
    }

    @Test
    fun `getBreeds should call API with custom parameters`() = runTest {
        val response = Response.success(emptyList<CatModel>())
        coEvery { catApi.getBreeds(any(), any(), any()) } returns response

        remoteDataSource.getBreeds(limit = 5, page = 2)

        coVerify {
            catApi.getBreeds(
                apiKey = CatsConfig.API_KEY,
                limit = 5,
                page = 2
            )
        }
    }

    @Test
    fun `getCatsWithBreeds should call searchCats with hasBreeds true`() = runTest {
        val catModels = listOf(CatModel("id1", "url1", 800, 600))
        val response = Response.success(catModels)
        coEvery {
            catApi.searchImages(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns response

        val result = remoteDataSource.getCatsWithBreeds(limit = 15, page = 1)

        assertTrue(result.isSuccessful)
        coVerify {
            catApi.searchImages(
                apiKey = CatsConfig.API_KEY,
                limit = 15,
                page = 1,
                size = CatsConfig.DEFAULT_SIZE,
                mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
                format = CatsConfig.DEFAULT_FORMAT,
                order = CatsConfig.DEFAULT_ORDER,
                hasBreeds = true
            )
        }
    }

    @Test
    fun `getCatsWithBreeds should use default parameters when not provided`() = runTest {
        val response = Response.success(emptyList<CatModel>())
        coEvery {
            catApi.searchImages(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns response

        remoteDataSource.getCatsWithBreeds()

        coVerify {
            catApi.searchImages(
                apiKey = CatsConfig.API_KEY,
                limit = CatsConfig.DEFAULT_LIMIT,
                page = 0,
                size = CatsConfig.DEFAULT_SIZE,
                mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
                format = CatsConfig.DEFAULT_FORMAT,
                order = CatsConfig.DEFAULT_ORDER,
                hasBreeds = true
            )
        }
    }
}
