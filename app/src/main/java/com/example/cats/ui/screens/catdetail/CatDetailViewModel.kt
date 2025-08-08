package com.example.cats.ui.screens.catdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cats.domain.AddFavoriteUseCase
import com.example.cats.domain.GetFavoriteIdForImageUseCase
import com.example.cats.domain.RemoveFavoriteUseCase
import com.example.cats.domain.SyncFavoritesUseCase
import com.example.cats.utils.SubIdProvider
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import retrofit2.HttpException

class CatDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val syncFavorites: SyncFavoritesUseCase,
    private val addFavorite: AddFavoriteUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
    private val getFavoriteIdForImage: GetFavoriteIdForImageUseCase
) : KoinComponent, ViewModel() {
    private val id: String = checkNotNull(savedStateHandle["id"])
    private val imageUrl: String = checkNotNull(savedStateHandle["imageUrl"])
    private val breedName: String = checkNotNull(savedStateHandle["breedName"])
    private val breedDescription: String = checkNotNull(savedStateHandle["breedDescription"])
    private val temperament: String = checkNotNull(savedStateHandle["temperament"])
    private val origin: String = checkNotNull(savedStateHandle["origin"])
    private val lifeSpan: String = checkNotNull(savedStateHandle["lifeSpan"])
    private val weight: String = checkNotNull(savedStateHandle["weight"])
    private val initialIsFavorite: Boolean = savedStateHandle.get<Boolean>("isFavorite") ?: false

    val viewData: CatDetailViewData = CatDetailViewDataImpl()

    init {
        viewModelScope.launch {
            syncFavorites(SubIdProvider.getSubId())
            viewData.presentImageUrl(imageUrl)
            viewData.presentBreedName(breedName)
            viewData.presentBreedDescription(breedDescription)
            viewData.presentTemperament(temperament)
            viewData.presentOrigin(origin)
            viewData.presentLifeSpan(lifeSpan)
            viewData.presentWeight(weight)
            viewData.presentIsFavorite(initialIsFavorite)
            viewData.presentIsFavorite(getFavoriteIdForImage(id) != null)
        }
    }

    fun onToggleFavorite() {
        viewModelScope.launch {
            runCatching {
                val subId = SubIdProvider.getSubId()
                if (!viewData.isFavorite.value) {
                    addFavorite(id, subId)
                    viewData.presentIsFavorite(true)
                } else {
                    getFavoriteIdForImage(id)?.let { fid ->
                        removeFavorite(fid)
                        viewData.presentIsFavorite(false)
                    }
                }
            }
                .onFailure { err ->
                    if (err is HttpException && err.code() == 429) {
                        viewData.presentShowRateLimitMessage(true)
                    }
                }
        }
    }
}
