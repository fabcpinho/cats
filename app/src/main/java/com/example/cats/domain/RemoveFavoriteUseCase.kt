package com.example.cats.domain

import com.example.cats.data.repository.CatsRepository

class RemoveFavoriteUseCase(
    private val repository: CatsRepository
) {
    suspend operator fun invoke(favoriteId: Int) {
        repository.removeFavorite(favoriteId)
    }
}


