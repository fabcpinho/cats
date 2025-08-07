package com.example.cats.domain

import app.cash.turbine.test
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetCatsUseCaseTest {

    private lateinit var repository: CatsRepository
    private lateinit var useCase: GetCatsUseCase

    private val sampleCats = listOf(
        CatModel("id1", "url1", 800, 600),
        CatModel("id2", "url2", 900, 700)
    )

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetCatsUseCase(repository)
    }

    @Test
    fun `invoke should return success result from repository`() = runTest {
        every { repository.getCats(any(), any(), any()) } returns flowOf(Result.success(sampleCats))

        useCase.invoke(limit = 10, page = 0, forceRefresh = false).test {
            val result = awaitItem()
            assertTrue(result.isSuccess)
            assertEquals(2, result.getOrNull()?.size)
            assertEquals("id1", result.getOrNull()?.get(0)?.id)
            awaitComplete()
        }

        verify { repository.getCats(10, 0, false) }
    }

    @Test
    fun `invoke should return failure result from repository`() = runTest {
        val exception = Exception("Network error")
        every { repository.getCats(any(), any(), any()) } returns flowOf(Result.failure(exception))

        useCase.invoke(limit = 5, page = 1, forceRefresh = true).test {
            val result = awaitItem()
            assertTrue(result.isFailure)
            assertEquals("Network error", result.exceptionOrNull()?.message)
            awaitComplete()
        }

        verify { repository.getCats(5, 1, true) }
    }

    @Test
    fun `invoke should use default parameters when not provided`() = runTest {
        every {
            repository.getCats(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        useCase.invoke().test {
            val result = awaitItem()
            assertTrue(result.isSuccess)
            assertTrue(result.getOrNull()?.isEmpty() == true)
            awaitComplete()
        }

        verify { repository.getCats(20, 0, false) }
    }

    @Test
    fun `invoke should handle multiple emissions from repository`() = runTest {
        val firstResult = Result.success(listOf(sampleCats[0]))
        val secondResult = Result.success(sampleCats)
        every { repository.getCats(any(), any(), any()) } returns flowOf(firstResult, secondResult)

        useCase.invoke().test {
            val firstEmission = awaitItem()
            assertTrue(firstEmission.isSuccess)
            assertEquals(1, firstEmission.getOrNull()?.size)

            val secondEmission = awaitItem()
            assertTrue(secondEmission.isSuccess)
            assertEquals(2, secondEmission.getOrNull()?.size)

            awaitComplete()
        }
    }

    @Test
    fun `invoke should pass through custom limit parameter`() = runTest {
        every {
            repository.getCats(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        useCase.invoke(limit = 50)

        verify { repository.getCats(50, 0, false) }
    }

    @Test
    fun `invoke should pass through custom page parameter`() = runTest {
        every {
            repository.getCats(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        useCase.invoke(page = 3)

        verify { repository.getCats(20, 3, false) }
    }

    @Test
    fun `invoke should pass through custom forceRefresh parameter`() = runTest {
        every {
            repository.getCats(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        useCase.invoke(forceRefresh = true)

        verify { repository.getCats(20, 0, true) }
    }

    @Test
    fun `invoke should handle empty result gracefully`() = runTest {
        every {
            repository.getCats(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        useCase.invoke().test {
            val result = awaitItem()
            assertTrue(result.isSuccess)
            assertNotNull(result.getOrNull())
            assertTrue(result.getOrNull()?.isEmpty() == true)
            awaitComplete()
        }
    }
}
