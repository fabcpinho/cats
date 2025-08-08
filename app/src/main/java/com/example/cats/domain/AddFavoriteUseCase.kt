package com.example.cats.domain

import com.example.cats.data.repository.CatsRepository

class AddFavoriteUseCase(
    private val repository: CatsRepository
) {
    suspend operator fun invoke(imageId: String, subId: String?): Int {
        return repository.addFavorite(imageId, subId)
    }
}


