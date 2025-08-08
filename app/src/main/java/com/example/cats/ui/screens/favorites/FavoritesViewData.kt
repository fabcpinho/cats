package com.example.cats.ui.screens.favorites

import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface FavoritesViewData {
    val showLoading: StateFlow<Boolean>
    val cats: StateFlow<List<CatModel>>
    val avgLifespanYears: StateFlow<Int?>
    val showRateLimitMessage: StateFlow<Boolean>

    fun presentShowLoading(value: Boolean)
    fun presentCats(value: List<CatModel>)
    fun presentAvgLifespan(value: Int?)
    fun presentShowRateLimitMessage(value: Boolean)
}

class FavoritesViewDataImpl : FavoritesViewData {
    override val showLoading = MutableStateFlow(false)
    override val cats: MutableStateFlow<List<CatModel>> = MutableStateFlow(emptyList())
    override val avgLifespanYears: MutableStateFlow<Int?> = MutableStateFlow(null)
    override val showRateLimitMessage = MutableStateFlow(false)

    override fun presentShowLoading(value: Boolean) {
        showLoading.value = value
    }

    override fun presentCats(value: List<CatModel>) {
        cats.value = value
    }

    override fun presentAvgLifespan(value: Int?) {
        avgLifespanYears.value = value
    }

    override fun presentShowRateLimitMessage(value: Boolean) {
        showRateLimitMessage.value = value
    }
}


