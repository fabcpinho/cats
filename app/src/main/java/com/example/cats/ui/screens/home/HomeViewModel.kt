package com.example.cats.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.model.CatModel
import com.example.cats.domain.GetCatsUseCase
import com.example.cats.utils.Constants.CATS_TAG
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

class HomeViewModel(
    private val getCatsUseCase: GetCatsUseCase
) : KoinComponent, ViewModel() {

    var viewData: HomeViewData = HomeViewDataImpl()

    private val _effect = MutableSharedFlow<HomeScreenEffect>()
    val effect = _effect.asSharedFlow()

    private var currentPage = 0
    private var isLoading = false
    private var filteredCats = emptyList<CatModel>()

    init {
        viewModelScope.launch {
            loadInitialCats()
        }
    }

    private suspend fun loadInitialCats() {
        if (isLoading) return

        isLoading = true
        viewData.presentShowLoading(true)

        try {
            getCatsUseCase(page = currentPage, forceRefresh = false).collect { result ->
                result.fold(
                    onSuccess = { cats ->
                        Log.d(CATS_TAG, "✅ HomeViewModel: Loaded ${cats.size} cats")
                        viewData.presentCats(cats)
                        filteredCats = cats
                        isLoading = false
                        viewData.presentShowLoading(false)
                    },
                    onFailure = { error ->
                        Log.e(CATS_TAG, "❌ HomeViewModel: Error loading cats: ${error.message}")
                        isLoading = false
                        viewData.presentShowLoading(false)
                    }
                )
            }
        } catch (e: Exception) {
            Log.e(CATS_TAG, "❌ HomeViewModel: Exception: ${e.message}")
            isLoading = false
            viewData.presentShowLoading(false)
        }
    }

    fun loadNextPage() {
        if (isLoading || !viewData.hasMoreData.value) return

        viewModelScope.launch {
            isLoading = true
            viewData.presentIsLoadingMore(true)

            try {
                currentPage++
                getCatsUseCase(page = currentPage, forceRefresh = false).collect { result ->
                    result.fold(
                        onSuccess = { allCats ->
                            Log.d(
                                CATS_TAG,
                                "✅ HomeViewModel: Loaded page $currentPage, total ${allCats.size} cats"
                            )
                            viewData.presentCats(allCats)

                            // Apply current search filter if any
                            val currentQuery = viewData.searchQuery.value
                            if (currentQuery.isNotEmpty()) {
                                filterCats(currentQuery)
                            }

                            isLoading = false
                            viewData.presentIsLoadingMore(false)
                        },
                        onFailure = { error ->
                            Log.e(
                                CATS_TAG,
                                "❌ HomeViewModel: Error loading page $currentPage: ${error.message}"
                            )
                            currentPage-- // Revert page increment on error
                            isLoading = false
                            viewData.presentIsLoadingMore(false)
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e(CATS_TAG, "❌ HomeViewModel: Exception on page $currentPage: ${e.message}")
                currentPage-- // Revert page increment on error
                isLoading = false
                viewData.presentIsLoadingMore(false)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        viewData.presentSearchQuery(query)
        filterCats(query)
    }

    private fun filterCats(query: String) {
        val allCats = viewData.cats.value
        if (query.isBlank()) {
            filteredCats = allCats
        } else {
            filteredCats = allCats.filter { cat ->
                cat.breeds?.any { breed ->
                    breed.name.contains(query, ignoreCase = true)
                } == true
            }
        }
        viewData.presentCats(filteredCats)
    }

    fun onCatClicked(cat: CatModel) {
        viewModelScope.launch {
            _effect.emit(HomeScreenEffect.ToCatDetails(cat))
        }
    }

    fun refreshCats() {
        viewModelScope.launch {
            currentPage = 0
            viewData.presentHasMoreData(true)
            loadInitialCats()
        }
    }
}
