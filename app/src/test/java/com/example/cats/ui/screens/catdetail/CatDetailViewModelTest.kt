package com.example.cats.ui.screens.catdetail

import app.cash.turbine.test
import androidx.lifecycle.SavedStateHandle
import com.example.cats.data.repository.CatsRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class CatDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createVm(repo: CatsRepository, favId: Int? = null): CatDetailViewModel {
        val saved = SavedStateHandle(
            mapOf(
                "id" to "img1",
                "imageUrl" to "url",
                "breedName" to "Bengal",
                "breedDescription" to "desc",
                "temperament" to "active",
                "origin" to "US",
                "lifeSpan" to "12",
                "weight" to "4"
            )
        )
        coEvery { repo.getFavoriteIdForImage("img1") } returns favId
        return CatDetailViewModel(saved, repo)
    }

    @Test
    fun `init populates state and favorite flag`() = runTest(testDispatcher) {
        val repo = mockk<CatsRepository>()
        coEvery { repo.syncFavorites(any()) } returns Unit
        val vm = createVm(repo, favId = 10)

        testDispatcher.scheduler.advanceUntilIdle()
        assert(vm.viewData.isFavorite.value)
        assert(vm.viewData.breedName.value == "Bengal")
    }

    @Test
    fun `toggle emits rate limit state on 429`() = runTest(testDispatcher) {
        val repo = mockk<CatsRepository>()
        val errorBody = "{\"message\":\"Rate limited\"}".toResponseBody("application/json".toMediaType())
        coEvery { repo.syncFavorites(any()) } returns Unit
        coEvery { repo.getFavoriteIdForImage("img1") } returns null
        coEvery { repo.addFavorite("img1", any()) } throws HttpException(Response.error<Unit>(429, errorBody))

        val vm = createVm(repo, favId = null)

        vm.onToggleFavorite()
        vm.viewData.showRateLimitMessage.test {
            testDispatcher.scheduler.advanceUntilIdle()
            skipItems(1)
            assert(awaitItem())
        }
    }
}


