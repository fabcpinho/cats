package com.example.cats.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.GetCatsUseCase
import com.example.cats.utils.Constants.CATS_TAG
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class CatsViewModel(
    private val getCatsUseCase: GetCatsUseCase,
    private val catsRepository: CatsRepository
) : ViewModel() {

    private val _catsState = MutableStateFlow<CatsUiState>(CatsUiState.Loading)
    val catsState: StateFlow<CatsUiState> = _catsState.asStateFlow()

    private var currentPage = 0
    private var isLoading = false
    private var isContinuousLoading = false

    init {
        initializeAndStartContinuousLoading()
    }

    private fun initializeAndStartContinuousLoading() {
        viewModelScope.launch {
            // Calculate the next page based on how many cats we have locally
            val localCount = catsRepository.getCatsCount()
            currentPage = localCount / 25  // Each page has 25 cats (DEFAULT_LIMIT)
            Log.d(
                CATS_TAG,
                "🚀 VM: App started - found $localCount local cats, resuming from page $currentPage"
            )

            // Load existing data first (if any)
            if (localCount > 0) {
                getCatsUseCase(
                    page = 0, // Page doesn't matter anymore for loading local data
                    forceRefresh = false
                ).collect { result ->
                    result.fold(
                        onSuccess = { existingData ->
                            if (existingData.isNotEmpty()) {
                                Log.d(
                                    CATS_TAG,
                                    "📱 VM: Found ${existingData.size} existing cats, showing them first"
                                )
                                _catsState.value = CatsUiState.Success(existingData)
                            }
                        },
                        onFailure = {
                            Log.d(CATS_TAG, "❌ VM: Could not load existing data")
                        }
                    )
                }
            }

            // Start continuous loading
            startContinuousLoading()
        }
    }

    private fun startContinuousLoading() {
        if (isContinuousLoading) return

        isContinuousLoading = true
        Log.d(CATS_TAG, "🔄 VM: Starting continuous loading from page $currentPage")

        viewModelScope.launch {
            while (isContinuousLoading) {
                try {
                    loadNextPageInternal()
                    // Wait 3 seconds between requests to avoid overwhelming the API
                    delay(3000)
                } catch (e: Exception) {
                    Log.d(CATS_TAG, "❌ VM: Error in continuous loading: ${e.message}")
                    // Wait longer on error before retrying
                    delay(10000)
                }
            }
        }
    }

    fun stopContinuousLoading() {
        Log.d(CATS_TAG, "⏹️ VM: Stopping continuous loading")
        isContinuousLoading = false
    }

    private suspend fun loadNextPageInternal() {
        if (isLoading) {
            Log.d(CATS_TAG, "⏳ VM: Already loading, skipping internal next page")
            return
        }

        Log.d(CATS_TAG, "📄 VM: Loading page $currentPage automatically")

        isLoading = true
        getCatsUseCase(
            page = currentPage,
            forceRefresh = false
        ).collect { result ->
            result.fold(
                onSuccess = { cats ->
                    Log.d(
                        CATS_TAG,
                        "✅ VM: Auto-load success - page $currentPage completed with ${cats.size} total cats"
                    )

                    // Check if we got new cats or if we've hit the end
                    val currentState = _catsState.value
                    if (currentState is CatsUiState.Success && cats.size == currentState.cats.size) {
                        // Same number of cats means we might have hit the end or got duplicates
                        val lastCatId =
                            if (currentState.cats.isNotEmpty()) currentState.cats.last().id else "none"
                        val newLastCatId = if (cats.isNotEmpty()) cats.last().id else "none"
                        if (lastCatId == newLastCatId) {
                            Log.d(
                                CATS_TAG,
                                "⚠️ VM: No new cats received! Might have reached API limit. Last cat: $lastCatId"
                            )
                            // Still increment but log this condition
                        } else {
                            Log.d(
                                CATS_TAG,
                                "✅ VM: Got same count but different cats - continuing..."
                            )
                        }
                    }

                    _catsState.value = CatsUiState.Success(cats)
                    currentPage++
                    isLoading = false
                },
                onFailure = { error ->
                    Log.d(CATS_TAG, "❌ VM: Auto-load error on page $currentPage - ${error.message}")
                    // Don't update the UI state on auto-load errors, just log and continue
                    isLoading = false
                }
            )
        }
    }

    fun loadCats(forceRefresh: Boolean = false) {
        if (isLoading && !forceRefresh) {
            Log.d(CATS_TAG, "⏳ VM: Already loading, skipping request")
            return
        }

        Log.d(CATS_TAG, "🎬 VM: loadCats(forceRefresh=$forceRefresh, currentPage=$currentPage)")
        
        viewModelScope.launch {
            isLoading = true
            _catsState.value = CatsUiState.Loading

            val pageToLoad = if (forceRefresh) 0 else currentPage
            Log.d(CATS_TAG, "📄 VM: Loading page $pageToLoad")

            getCatsUseCase(
                page = pageToLoad,
                forceRefresh = forceRefresh
            ).collect { result ->
                result.fold(
                    onSuccess = { cats ->
                        if (forceRefresh) {
                            currentPage = 0
                            Log.d(CATS_TAG, "🔄 VM: Reset currentPage to 0 (force refresh)")
                        }
                        Log.d(CATS_TAG, "✅ VM: Success - received ${cats.size} cats, updating UI")
                        _catsState.value = CatsUiState.Success(cats)
                        isLoading = false
                    },
                    onFailure = { error ->
                        Log.d(CATS_TAG, "❌ VM: Error - ${error.message}")
                        _catsState.value = CatsUiState.Error(error.message ?: "Unknown error")
                        isLoading = false
                    }
                )
            }
        }
    }

    fun loadNextPage() {
        if (isLoading) {
            Log.d(CATS_TAG, "⏳ VM: Already loading, skipping next page request")
            return
        }

        val nextPage = currentPage + 1
        Log.d(CATS_TAG, "📄 VM: loadNextPage() - loading page $nextPage (current=$currentPage)")

        viewModelScope.launch {
            isLoading = true

            getCatsUseCase(
                page = nextPage,
                forceRefresh = false
            ).collect { result ->
                result.fold(
                    onSuccess = { cats ->
                        currentPage = nextPage
                        Log.d(
                            CATS_TAG,
                            "✅ VM: Next page success - now on page $currentPage with ${cats.size} total cats"
                        )
                        _catsState.value = CatsUiState.Success(cats)
                        isLoading = false
                    },
                    onFailure = { error ->
                        Log.d(CATS_TAG, "❌ VM: Next page error - ${error.message}")
                        _catsState.value = CatsUiState.Error(error.message ?: "Unknown error")
                        isLoading = false
                    }
                )
            }
        }
    }

    fun refreshCats() {
        Log.d(CATS_TAG, "🔄 VM: refreshCats() - resetting to page 0")
        stopContinuousLoading()
        currentPage = 0
        loadCats(forceRefresh = true)
        // Restart continuous loading
        startContinuousLoading()
    }

    override fun onCleared() {
        super.onCleared()
        stopContinuousLoading()
    }
}


sealed class CatsUiState {
    object Loading : CatsUiState()
    data class Success(val cats: List<CatModel>) : CatsUiState()
    data class Error(val message: String) : CatsUiState()
}
