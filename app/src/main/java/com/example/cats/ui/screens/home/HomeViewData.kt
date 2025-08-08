package com.example.cats.ui.screens.home

import com.example.cats.data.model.CatModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface HomeViewData {
    val showLoading: StateFlow<Boolean>
    val cats: StateFlow<List<CatModel>>
    val isLoadingMore: StateFlow<Boolean>
    val hasMoreData: StateFlow<Boolean>
    val searchQuery: StateFlow<String>
    val showRateLimitMessage: StateFlow<Boolean>

    fun presentShowLoading(value: Boolean)
    fun presentCats(value: List<CatModel>)
    fun presentIsLoadingMore(value: Boolean)
    fun presentHasMoreData(value: Boolean)
    fun presentSearchQuery(value: String)
    fun presentShowRateLimitMessage(value: Boolean)
}

class HomeViewDataImpl : HomeViewData {
    override val showLoading = MutableStateFlow(false)
    override val cats: MutableStateFlow<List<CatModel>> = MutableStateFlow(emptyList())
    override val isLoadingMore = MutableStateFlow(false)
    override val hasMoreData = MutableStateFlow(true)
    override val searchQuery = MutableStateFlow("")
    override val showRateLimitMessage = MutableStateFlow(false)

    override fun presentShowLoading(value: Boolean) {
        showLoading.value = value
    }

    override fun presentCats(value: List<CatModel>) {
        cats.value = value
    }

    override fun presentIsLoadingMore(value: Boolean) {
        isLoadingMore.value = value
    }

    override fun presentHasMoreData(value: Boolean) {
        hasMoreData.value = value
    }

    override fun presentSearchQuery(value: String) {
        searchQuery.value = value
    }

    override fun presentShowRateLimitMessage(value: Boolean) {
        showRateLimitMessage.value = value
    }
}
