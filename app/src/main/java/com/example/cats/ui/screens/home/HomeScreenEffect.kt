package com.example.cats.ui.screens.home

import com.example.cats.data.model.CatModel

sealed class HomeScreenEffect {
    data class ToCatDetails(val catModel: CatModel) : HomeScreenEffect()
}
