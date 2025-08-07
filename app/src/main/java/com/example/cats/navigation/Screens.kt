package com.example.cats.navigation

import kotlinx.serialization.Serializable

sealed class Graphs {
    @Serializable
    object AppGraph
}

sealed class Screens {
    @Serializable
    object Home

    @Serializable
    object CatsList

    @Serializable
    object Favorites

    @Serializable
    data class CatDetails(
        val id: String,
        val imageUrl: String,
        val breedName: String,
        val breedDescription: String,
        val temperament: String,
        val origin: String,
        val lifeSpan: String,
        val weight: String
    )
}
