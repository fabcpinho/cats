package com.example.cats.navigation

import kotlinx.serialization.Serializable

sealed class Graphs {
    @Serializable
    object AppGraph
}

sealed class Screens {
    @Serializable
    object Favorites

    @Serializable
    object CatsList

    @Serializable
    data class CatDetails(
        val id: String,
        val imageUrl: String,
        val breedName: String,
        val breedDescription: String,
        val temperament: String,
        val origin: String,
        val lifeSpan: String,
        val weight: String,
        val isFavorite: Boolean = false
    )
}
