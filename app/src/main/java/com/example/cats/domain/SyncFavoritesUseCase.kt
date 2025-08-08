package com.example.cats.domain

import com.example.cats.data.repository.CatsRepository

class SyncFavoritesUseCase(
    private val repository: CatsRepository
) {
    suspend operator fun invoke(subId: String?) {
        repository.syncFavorites(subId)
    }
}


