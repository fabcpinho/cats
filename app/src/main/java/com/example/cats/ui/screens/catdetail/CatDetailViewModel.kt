package com.example.cats.ui.screens.catdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import org.koin.core.component.KoinComponent

class CatDetailViewModel(
    savedStateHandle: SavedStateHandle
) : KoinComponent, ViewModel() {
    val id: String = checkNotNull(savedStateHandle["id"])
    val imageUrl: String = checkNotNull(savedStateHandle["imageUrl"])
    val breedName: String = checkNotNull(savedStateHandle["breedName"])
    val breedDescription: String = checkNotNull(savedStateHandle["breedDescription"])
    val temperament: String = checkNotNull(savedStateHandle["temperament"])
    val origin: String = checkNotNull(savedStateHandle["origin"])
    val lifeSpan: String = checkNotNull(savedStateHandle["lifeSpan"])
    val weight: String = checkNotNull(savedStateHandle["weight"])
}
