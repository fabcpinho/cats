package com.example.cats.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import com.example.cats.utils.SubIdProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import retrofit2.HttpException

class FavoritesViewModel(
    private val repository: CatsRepository
) : ViewModel() {

    val viewData: FavoritesViewData = FavoritesViewDataImpl()

    private val _effect = MutableSharedFlow<FavoritesScreenEffect>()
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            viewData.presentShowLoading(true)
            syncFavorites()
            observeFavorites()
            viewData.presentShowLoading(false)
        }
    }

    private suspend fun observeFavorites() {
        repository.observeFavoriteCats().collectLatest { list ->
            viewData.presentCats(list)
            viewData.presentAvgLifespan(calculateAverageLifespanYears(list))
        }
    }

    private suspend fun syncFavorites() {
        runCatching { repository.syncFavorites(SubIdProvider.getSubId()) }
            .onFailure { err ->
                if (err is HttpException && err.code() == 429) {
                    viewData.presentShowRateLimitMessage(true)
                }
            }
    }

    fun onCatClicked(cat: CatModel) {
        viewModelScope.launch { _effect.emit(FavoritesScreenEffect.ToCatDetails(cat)) }
    }

    private fun calculateAverageLifespanYears(cats: List<CatModel>): Int? {
        val values = cats.mapNotNull { cat ->
            val span = cat.breeds.firstOrNull()?.life_span?.trim() ?: return@mapNotNull null
            val lower = span.split("-").firstOrNull()?.trim()?.toIntOrNull()
            lower
        }
        if (values.isEmpty()) return null
        return (values.sum() / values.size)
    }
}


