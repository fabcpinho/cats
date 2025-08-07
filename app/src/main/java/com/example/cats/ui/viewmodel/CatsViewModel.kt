package com.example.cats.ui.viewmodel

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

    private val _catsState = MutableStateFlow<CatsUiState>(CatsUiState.Loading)
    val catsState: StateFlow<CatsUiState> = _catsState.asStateFlow()

    init {
        loadCats()
    }

    fun loadCats(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _catsState.value = CatsUiState.Loading

            getCatsUseCase(
                limit = 10, // Start with 10 cats for testing
                page = 0,
                forceRefresh = forceRefresh
            ).collect { result ->
                result.fold(
                    onSuccess = { cats ->
                        _catsState.value = CatsUiState.Success(cats)
                    },
                    onFailure = { error ->
                        _catsState.value = CatsUiState.Error(error.message ?: "Unknown error")
                    }
                )
            }
        }
    }

    fun refreshCats() {
        loadCats(forceRefresh = true)
    }
}


sealed class CatsUiState {
    object Loading : CatsUiState()
    data class Success(val cats: List<CatModel>) : CatsUiState()
    data class Error(val message: String) : CatsUiState()
}
