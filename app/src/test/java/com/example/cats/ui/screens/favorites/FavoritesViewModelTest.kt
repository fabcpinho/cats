package com.example.cats.ui.screens.favorites

import app.cash.turbine.test
import com.example.cats.data.model.BreedModel
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.ObserveFavoriteCatsUseCase
import com.example.cats.domain.SyncFavoritesUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `observe favorites updates cats and avg lifespan`() = runTest(testDispatcher) {
        val repo = mockk<CatsRepository>()
        val breeds = listOf(BreedModel(id = "b1", name = "Abyssinian", temperament = "Active", origin = "Egypt", description = "desc", life_span = "14", weight = com.example.cats.data.model.WeightModel(metric = "3-5")))
        val cat = CatModel(id = "1", url = "u", width = 100, height = 100, breeds = breeds)
        coEvery { repo.syncFavorites(any()) } returns Unit
        coEvery { repo.observeFavoriteCats() } returns flowOf(listOf(cat))

        val observe = ObserveFavoriteCatsUseCase(repo)
        val sync = SyncFavoritesUseCase(repo)
        val vm = FavoritesViewModel(observe, sync)

        testDispatcher.scheduler.advanceUntilIdle()
        assert(vm.viewData.cats.value.size == 1)
        assert(vm.viewData.avgLifespanYears.value == 14)
    }

    @Test
    fun `syncFavorites 429 sets rate limit state`() = runTest(testDispatcher) {
        val repo = mockk<CatsRepository>()
        val errorBody = "{\"message\":\"Rate limited\"}".toResponseBody("application/json".toMediaType())
        coEvery { repo.syncFavorites(any()) } throws HttpException(Response.error<Unit>(429, errorBody))
        // Start with empty stream; it will still collect
        val shared = MutableSharedFlow<List<CatModel>>(replay = 1)
        shared.tryEmit(emptyList())
        coEvery { repo.observeFavoriteCats() } returns shared

        val observe = ObserveFavoriteCatsUseCase(repo)
        val sync = SyncFavoritesUseCase(repo)
        val vm = FavoritesViewModel(observe, sync)

        vm.viewData.showRateLimitMessage.test {
            testDispatcher.scheduler.advanceUntilIdle()
            skipItems(1)
            val shown = awaitItem()
            assert(shown)
        }
    }
}


