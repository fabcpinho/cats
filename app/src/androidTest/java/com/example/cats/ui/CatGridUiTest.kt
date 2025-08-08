package com.example.cats.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.cats.data.model.BreedModel
import com.example.cats.data.model.CatModel
import com.example.cats.ui.screens.composables.CatGrid
import org.junit.Rule
import org.junit.Test

class CatGridUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun catGrid_showsItems_andSearchBar() {
        val cats = listOf(
            CatModel(
                id = "1",
                url = "u1",
                width = 1,
                height = 1,
                breeds = listOf(BreedModel("b1", "Abyssinian"))
            ),
            CatModel(
                id = "2",
                url = "u2",
                width = 1,
                height = 1,
                breeds = listOf(BreedModel("b2", "Bengal"))
            )
        )
        composeRule.setContent {
            CatGrid(
                cats = cats,
                isLoading = false,
                isLoadingMore = false,
                hasMoreData = true,
                searchQuery = "",
                showSearchBar = true,
                onSearchQueryChanged = {},
                onCatClicked = {},
                onLoadMore = {}
            )
        }

        composeRule.onNodeWithText("Search by breed name…").assertIsDisplayed()
        composeRule.onNodeWithText("Abyssinian").assertIsDisplayed()
        composeRule.onNodeWithText("Bengal").assertIsDisplayed()
    }
}


