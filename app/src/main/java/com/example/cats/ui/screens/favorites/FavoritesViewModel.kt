package com.example.cats.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.data.model.CatModel
import com.example.cats.domain.ObserveFavoriteCatsUseCase
import com.example.cats.domain.SyncFavoritesUseCase
import com.example.cats.utils.SubIdProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import retrofit2.HttpException

class FavoritesViewModel(
    private val observeFavoriteCats: ObserveFavoriteCatsUseCase,
    private val syncFavorites: SyncFavoritesUseCase
) : ViewModel() {

    val viewData: FavoritesViewData = FavoritesViewDataImpl()

    private val _effect = MutableSharedFlow<FavoritesScreenEffect>()
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            viewData.presentShowLoading(true)
            runCatching { syncFavorites(SubIdProvider.getSubId()) }
                .onFailure { err ->
                    if (err is HttpException && err.code() == 429) {
                        viewData.presentShowRateLimitMessage(true)
                    }
                }
            observeFavorites()
            viewData.presentShowLoading(false)
        }
    }

    private suspend fun observeFavorites() {
        observeFavoriteCats().collectLatest { list ->
            viewData.presentCats(list)
            viewData.presentAvgLifespan(calculateAverageLifespanYears(list))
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


