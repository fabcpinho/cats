package com.example.cats.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.AddFavoriteUseCase
import com.example.cats.domain.GetFavoriteIdForImageUseCase
import com.example.cats.domain.RemoveFavoriteUseCase
import com.example.cats.domain.SyncFavoritesUseCase
import com.example.cats.ui.screens.catdetail.CatDetailViewModel
import com.example.cats.ui.screens.catdetail.DetailsFavoriteAction
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test

class CatDetailUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun detailsFavoriteAction_togglesContentDescriptionOnClick() {
        val repo = mockk<CatsRepository>()
        coEvery { repo.syncFavorites(any()) } returns Unit
        coEvery { repo.addFavorite(any(), any()) } returns 123
        coEvery { repo.getFavoriteIdForImage("img1") } returns null

        val vm = CatDetailViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "id" to "img1",
                    "imageUrl" to "https://example.com/img.jpg",
                    "breedName" to "Bengal",
                    "breedDescription" to "desc",
                    "temperament" to "active",
                    "origin" to "US",
                    "lifeSpan" to "12",
                    "weight" to "4",
                    "isFavorite" to false
                )
            ),
            syncFavorites = SyncFavoritesUseCase(repo),
            addFavorite = AddFavoriteUseCase(repo),
            removeFavorite = RemoveFavoriteUseCase(repo),
            getFavoriteIdForImage = GetFavoriteIdForImageUseCase(repo)
        )

        composeRule.setContent {
            DetailsFavoriteAction(viewModel = vm)
        }

        composeRule.onNodeWithContentDescription("Add to favourites").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Add to favourites").performClick()

        composeRule.onNodeWithContentDescription("Remove from favourites").assertIsDisplayed()
    }
}


