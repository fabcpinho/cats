package com.example.cats.ui.viewmodel

import app.cash.turbine.test
import com.example.cats.data.model.CatModel
import com.example.cats.domain.GetCatsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatsViewModelTest {

    private lateinit var getCatsUseCase: GetCatsUseCase
    private lateinit var viewModel: CatsViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val sampleCats = listOf(
        CatModel("id1", "url1", 800, 600),
        CatModel("id2", "url2", 900, 700)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getCatsUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be Loading`() = runTest {
        every {
            getCatsUseCase.invoke(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        viewModel = CatsViewModel(getCatsUseCase)

        assertEquals(CatsUiState.Loading, viewModel.catsState.value)
    }

    @Test
    fun `init should load cats and update state to Success`() = runTest {
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                sampleCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        viewModel.catsState.test {
            val state = awaitItem()
            assertTrue(state is CatsUiState.Success)
            assertEquals(2, (state as CatsUiState.Success).cats.size)
            assertEquals("id1", state.cats[0].id)
        }

        verify { getCatsUseCase.invoke(10, 0, false) }
    }

    @Test
    fun `init should update state to Error when use case fails`() = runTest {
        val exception = Exception("Network error")
        every {
            getCatsUseCase.invoke(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.failure(exception))

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        viewModel.catsState.test {
            val state = awaitItem()
            assertTrue(state is CatsUiState.Error)
            assertEquals("Network error", (state as CatsUiState.Error).message)
        }
    }

    @Test
    fun `loadCats should eventually result in Success state`() = runTest {
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                sampleCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        // Call loadCats and verify the final state
        viewModel.loadCats()
        advanceUntilIdle()

        val finalState = viewModel.catsState.value
        assertTrue(finalState is CatsUiState.Success)
        assertEquals(2, (finalState as CatsUiState.Success).cats.size)
    }

    @Test
    fun `loadCats should call use case with correct parameters`() = runTest {
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                sampleCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        viewModel.loadCats(forceRefresh = true)
        advanceUntilIdle()

        verify { getCatsUseCase.invoke(10, 0, true) }
    }

    @Test
    fun `loadCats should handle multiple emissions from use case`() = runTest {
        val firstResult = Result.success(listOf(sampleCats[0]))
        val secondResult = Result.success(sampleCats)
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            firstResult,
            secondResult
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        val finalState = viewModel.catsState.value
        assertTrue(finalState is CatsUiState.Success)
        assertEquals(2, (finalState as CatsUiState.Success).cats.size)
    }

    @Test
    fun `refreshCats should call loadCats with forceRefresh true`() = runTest {
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                sampleCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        viewModel.refreshCats()
        advanceUntilIdle()

        verify { getCatsUseCase.invoke(10, 0, true) }
    }

    @Test
    fun `refreshCats should eventually result in Success state`() = runTest {
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                sampleCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        // Call refresh and verify the final state
        viewModel.refreshCats()
        advanceUntilIdle()

        val finalState = viewModel.catsState.value
        assertTrue(finalState is CatsUiState.Success)
        assertEquals(2, (finalState as CatsUiState.Success).cats.size)
    }

    @Test
    fun `error state should contain correct error message`() = runTest {
        val customError = Exception("Custom error message")
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.failure(
                customError
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        val state = viewModel.catsState.value
        assertTrue(state is CatsUiState.Error)
        assertEquals("Custom error message", (state as CatsUiState.Error).message)
    }

    @Test
    fun `success state should contain correct cats data`() = runTest {
        val customCats = listOf(
            CatModel("custom1", "custom-url1", 1000, 800),
            CatModel("custom2", "custom-url2", 1200, 900),
            CatModel("custom3", "custom-url3", 1100, 850)
        )
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.success(
                customCats
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        val state = viewModel.catsState.value
        assertTrue(state is CatsUiState.Success)
        val successState = state as CatsUiState.Success
        assertEquals(3, successState.cats.size)
        assertEquals("custom1", successState.cats[0].id)
        assertEquals("custom-url2", successState.cats[1].url)
        assertEquals(1100, successState.cats[2].width)
    }

    @Test
    fun `empty cats list should still be Success state`() = runTest {
        every {
            getCatsUseCase.invoke(
                any(),
                any(),
                any()
            )
        } returns flowOf(Result.success(emptyList()))

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        val state = viewModel.catsState.value
        assertTrue(state is CatsUiState.Success)
        assertTrue((state as CatsUiState.Success).cats.isEmpty())
    }

    @Test
    fun `exception with null message should use default error message`() = runTest {
        val exceptionWithNullMessage = RuntimeException(null as String?)
        every { getCatsUseCase.invoke(any(), any(), any()) } returns flowOf(
            Result.failure(
                exceptionWithNullMessage
            )
        )

        viewModel = CatsViewModel(getCatsUseCase)
        advanceUntilIdle()

        val state = viewModel.catsState.value
        assertTrue(state is CatsUiState.Error)
        assertEquals("Unknown error", (state as CatsUiState.Error).message)
    }
}
