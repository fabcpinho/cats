package com.example.cats.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cats.ui.common.launchEffect
import com.example.cats.ui.screens.composables.CatGrid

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cats App") }
            )
        }
    ) { paddingValues ->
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
            modifier = Modifier.padding(paddingValues)
        )
    }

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
                val breed = it.catModel.breeds?.firstOrNull()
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
