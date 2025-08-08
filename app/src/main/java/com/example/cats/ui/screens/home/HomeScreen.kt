package com.example.cats.ui.screens.home

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cats.data.model.BreedModel
import com.example.cats.data.model.CatModel
import com.example.cats.ui.common.launchEffect
import com.example.cats.ui.screens.composables.CatGrid
import com.example.cats.ui.theme.CatsTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCatDetails: (String, String, String, String, String, String, String, String) -> Unit
) {
    val cats by viewModel.viewData.cats.collectAsStateWithLifecycle()
    val isLoading by viewModel.viewData.showLoading.collectAsStateWithLifecycle()
    val isLoadingMore by viewModel.viewData.isLoadingMore.collectAsStateWithLifecycle()
    val hasMoreData by viewModel.viewData.hasMoreData.collectAsStateWithLifecycle()
    val searchQuery by viewModel.viewData.searchQuery.collectAsStateWithLifecycle()

    CatGrid(
        cats = cats,
        isLoading = isLoading,
        isLoadingMore = isLoadingMore,
        hasMoreData = hasMoreData,
        searchQuery = searchQuery,
        showSearchBar = true,
        onSearchQueryChanged = { query -> viewModel.onSearchQueryChanged(query) },
        onCatClicked = { cat -> viewModel.onCatClicked(cat) },
        onLoadMore = { viewModel.loadNextPage() },
        modifier = Modifier
    )

    HandleEffects(viewModel, onNavigateToCatDetails)
}

@Composable
private fun HandleEffects(
    viewModel: HomeViewModel,
    onNavigateToCatDetails: (String, String, String, String, String, String, String, String) -> Unit
) {
    viewModel.effect.launchEffect {
        when (it) {
            is HomeScreenEffect.ToCatDetails -> {
                val breed = it.catModel.breeds.firstOrNull()
                onNavigateToCatDetails(
                    it.catModel.id,
                    it.catModel.url,
                    breed?.name ?: "Unknown Breed",
                    breed?.description ?: "",
                    breed?.temperament ?: "",
                    breed?.origin ?: "",
                    breed?.life_span ?: "",
                    breed?.weight?.metric ?: ""
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val cats = listOf(
        CatModel(
            id = "1",
            url = "",
            width = 100,
            height = 100,
            breeds = listOf(BreedModel(id = "b1", name = "Abyssinian"))
        ),
        CatModel(
            id = "2",
            url = "",
            width = 120,
            height = 120,
            breeds = listOf(BreedModel(id = "b2", name = "Bengal"))
        )
    )
    CatsTheme {
        CatGrid(
            cats = cats,
            isLoading = false,
            isLoadingMore = false,
            hasMoreData = true,
            searchQuery = "",
            showSearchBar = true,
            onSearchQueryChanged = {},
            onCatClicked = {},
            onLoadMore = {},
            modifier = Modifier
        )
    }
}
