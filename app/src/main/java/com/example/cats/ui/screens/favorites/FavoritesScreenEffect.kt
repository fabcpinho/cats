package com.example.cats.ui.screens.favorites

import com.example.cats.data.model.CatModel

sealed class FavoritesScreenEffect {
    data class ToCatDetails(val catModel: CatModel) : FavoritesScreenEffect()
}


