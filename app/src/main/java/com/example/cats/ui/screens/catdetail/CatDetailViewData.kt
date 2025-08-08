package com.example.cats.ui.screens.catdetail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface CatDetailViewData {
    val imageUrl: StateFlow<String>
    val breedName: StateFlow<String>
    val breedDescription: StateFlow<String>
    val temperament: StateFlow<String>
    val origin: StateFlow<String>
    val lifeSpan: StateFlow<String>
    val weight: StateFlow<String>

    val isFavorite: StateFlow<Boolean>
    val showRateLimitMessage: StateFlow<Boolean>

    fun presentImageUrl(value: String)
    fun presentBreedName(value: String)
    fun presentBreedDescription(value: String)
    fun presentTemperament(value: String)
    fun presentOrigin(value: String)
    fun presentLifeSpan(value: String)
    fun presentWeight(value: String)

    fun presentIsFavorite(value: Boolean)
    fun presentShowRateLimitMessage(value: Boolean)
}

class CatDetailViewDataImpl : CatDetailViewData {
    override val imageUrl = MutableStateFlow("")
    override val breedName = MutableStateFlow("")
    override val breedDescription = MutableStateFlow("")
    override val temperament = MutableStateFlow("")
    override val origin = MutableStateFlow("")
    override val lifeSpan = MutableStateFlow("")
    override val weight = MutableStateFlow("")

    override val isFavorite = MutableStateFlow(false)
    override val showRateLimitMessage = MutableStateFlow(false)

    override fun presentImageUrl(value: String) {
        imageUrl.value = value
    }

    override fun presentBreedName(value: String) {
        breedName.value = value
    }

    override fun presentBreedDescription(value: String) {
        breedDescription.value = value
    }

    override fun presentTemperament(value: String) {
        temperament.value = value
    }

    override fun presentOrigin(value: String) {
        origin.value = value
    }

    override fun presentLifeSpan(value: String) {
        lifeSpan.value = value
    }

    override fun presentWeight(value: String) {
        weight.value = value
    }

    override fun presentIsFavorite(value: Boolean) {
        isFavorite.value = value
    }

    override fun presentShowRateLimitMessage(value: Boolean) {
        showRateLimitMessage.value = value
    }
}


