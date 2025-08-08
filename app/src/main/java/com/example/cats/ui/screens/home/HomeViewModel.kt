package com.example.cats.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.GetCatsUseCase
import com.example.cats.utils.SubIdProvider
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import retrofit2.HttpException

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val getCatsUseCase: GetCatsUseCase,
    private val repository: CatsRepository
) : KoinComponent, ViewModel() {

    var viewData: HomeViewData = HomeViewDataImpl()

    private val _effect = MutableSharedFlow<HomeScreenEffect>()
    val effect = _effect.asSharedFlow()

    private var currentPage = 0
    private var isLoading = false
    private var filteredCats = emptyList<CatModel>()
    private val allCatsSource: MutableStateFlow<List<CatModel>> = MutableStateFlow(emptyList())
    private var lastSuccessfulCatCount = 0
    private val breedSearchText: MutableStateFlow<String> = MutableStateFlow("")

    init {
        viewModelScope.launch {
            // Sync favorites once on app start so favorite states are available offline
            runCatching { repository.syncFavorites(SubIdProvider.getSubId()) }
            loadInitialCats()
        }

        viewModelScope.launch {
            breedSearchText
                .debounce(250)
                .distinctUntilChanged()
                .collect { q ->
                    filterCats(q)
                }
        }
    }

    private suspend fun loadInitialCats() {
        if (isLoading) return

        isLoading = true
        viewData.presentShowLoading(true)

        try {
            getCatsUseCase(page = currentPage, forceRefresh = false).catch { e ->
                emit(Result.failure(e))
            }.collect { result ->
                result.fold(onSuccess = { cats ->
                    if (cats.isNotEmpty()) {
                        val calculatedPage = (cats.size - 1) / DEFAULT_LIMIT
                        if (calculatedPage > currentPage) {
                            currentPage = calculatedPage
                        }
                        lastSuccessfulCatCount = cats.size
                    }

                    allCatsSource.value = cats
                    // Present according to current query (empty = all)
                    filterCats(viewData.searchQuery.value)
                    filteredCats = viewData.cats.value
                    isLoading = false
                    viewData.presentShowLoading(false)
                }, onFailure = { _ ->
                    isLoading = false
                    viewData.presentShowLoading(false)
                })
            }
        } catch (e: Exception) {
            isLoading = false
            viewData.presentShowLoading(false)
        }
    }

    fun loadNextPage() {
        if (isLoading || !viewData.hasMoreData.value || viewData.searchQuery.value.isNotBlank()) {
            return
        }
        viewModelScope.launch {
            isLoading = true
            viewData.presentIsLoadingMore(true)

            val previousCatCount = allCatsSource.value.size

            try {
                currentPage++
                getCatsUseCase(page = currentPage, forceRefresh = false).catch { e ->
                    emit(Result.failure(e))
                }.collect { result ->
                    result.fold(
                        onSuccess = { allCats ->

                            if (allCats.size <= previousCatCount) {
                                viewData.presentHasMoreData(false)
                                currentPage--
                            } else {
                                lastSuccessfulCatCount = allCats.size
                            }

                            allCatsSource.value = allCats
                            filterCats(viewData.searchQuery.value)

                            isLoading = false
                            viewData.presentIsLoadingMore(false)
                        },
                        onFailure = { err ->
                            if (err is HttpException && err.code() == 429) {
                                viewData.presentShowRateLimitMessage(true)
                            }
                            currentPage--
                            isLoading = false
                            viewData.presentIsLoadingMore(false)
                        })
                }
            } catch (e: Exception) {
                currentPage--
                isLoading = false
                viewData.presentIsLoadingMore(false)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        // Update UI text immediately for a responsive TextField
        viewData.presentSearchQuery(query)
        // Debounce the actual filtering work
        breedSearchText.value = query
    }

    private fun filterCats(query: String) {
        val base = allCatsSource.value
        filteredCats = if (query.isBlank()) {
            base
        } else {
            base.filter { cat ->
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
}
