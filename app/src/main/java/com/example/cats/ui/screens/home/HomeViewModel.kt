package com.example.cats.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.model.CatModel
import com.example.cats.domain.GetCatsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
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
    private var lastSuccessfulCatCount = 0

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
            getCatsUseCase(page = currentPage, forceRefresh = false)
                .catch { e ->
                    emit(Result.failure(e))
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { cats ->


                            if (cats.isNotEmpty()) {
                                val calculatedPage = (cats.size - 1) / DEFAULT_LIMIT
                                if (calculatedPage > currentPage) {
                                    currentPage = calculatedPage
                                }
                                lastSuccessfulCatCount = cats.size
                            }

                            viewData.presentCats(cats)
                            filteredCats = cats
                            isLoading = false
                            viewData.presentShowLoading(false)
                        },
                        onFailure = { _ ->
                            isLoading = false
                            viewData.presentShowLoading(false)
                        }
                    )
                }
        } catch (e: Exception) {
            isLoading = false
            viewData.presentShowLoading(false)
        }
    }

    fun loadNextPage() {
        if (isLoading || !viewData.hasMoreData.value) {
            return
        }
        viewModelScope.launch {
            isLoading = true
            viewData.presentIsLoadingMore(true)

            val previousCatCount = viewData.cats.value.size

            try {
                currentPage++
                getCatsUseCase(page = currentPage, forceRefresh = false)
                    .catch { e ->
                        emit(Result.failure(e))
                    }
                    .collect { result ->
                        result.fold(
                            onSuccess = { allCats ->

                                if (allCats.size <= previousCatCount) {
                                    viewData.presentHasMoreData(false)
                                    currentPage--
                                } else {
                                    lastSuccessfulCatCount = allCats.size

                                    val newCatsLoaded = allCats.size - previousCatCount
                                    if (newCatsLoaded < DEFAULT_LIMIT) {

                                    }
                                }

                                viewData.presentCats(allCats)

                                val currentQuery = viewData.searchQuery.value
                                if (currentQuery.isNotEmpty()) {
                                    filterCats(currentQuery)
                                }

                                isLoading = false
                                viewData.presentIsLoadingMore(false)
                            },
                            onFailure = { _ ->
                                currentPage--
                                isLoading = false
                                viewData.presentIsLoadingMore(false)
                            }
                        )
                    }
            } catch (e: Exception) {
                currentPage--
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
                cat.breeds.any { breed ->
                    breed.name.contains(query, ignoreCase = true)
                }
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
            lastSuccessfulCatCount = 0
            viewData.presentHasMoreData(true)
            loadInitialCats()
        }
    }
}
