package com.example.cats.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.model.CatModel
import com.example.cats.domain.GetCatsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class CatsViewModel(
    private val getCatsUseCase: GetCatsUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "CATS_TAG"
    }

    private val _catsState = MutableStateFlow<CatsUiState>(CatsUiState.Loading)
    val catsState: StateFlow<CatsUiState> = _catsState.asStateFlow()

    init {

        loadCats()
    }


    fun loadCats(forceRefresh: Boolean = false) {
        Log.d(TAG, "Starting to load cats... forceRefresh: $forceRefresh")

        viewModelScope.launch {
            _catsState.value = CatsUiState.Loading

            getCatsUseCase(
                limit = 10, // Start with 10 cats for testing
                page = 0,
                forceRefresh = forceRefresh
            ).collect { result ->
                result.fold(
                    onSuccess = { cats ->
                        Log.d(TAG, "✅ Successfully loaded ${cats.size} cats")
                        cats.forEachIndexed { index, cat ->
                            Log.d(
                                TAG,
                                "Cat $index: ID=${cat.id}, URL=${cat.url}, Size=${cat.width}x${cat.height}"
                            )
                            if (cat.breeds.isNotEmpty()) {
                                Log.d(TAG, "  └── Breeds: ${cat.breeds.joinToString { it.name }}")
                            }
                        }
                        _catsState.value = CatsUiState.Success(cats)
                    },
                    onFailure = { error ->
                        Log.e(TAG, "❌ Failed to load cats: ${error.message}", error)
                        _catsState.value = CatsUiState.Error(error.message ?: "Unknown error")
                    }
                )
            }
        }
    }


    fun refreshCats() {
        Log.d(TAG, "🔄 Refreshing cats data...")
        loadCats(forceRefresh = true)
    }
}


sealed class CatsUiState {
    object Loading : CatsUiState()
    data class Success(val cats: List<CatModel>) : CatsUiState()
    data class Error(val message: String) : CatsUiState()
}
