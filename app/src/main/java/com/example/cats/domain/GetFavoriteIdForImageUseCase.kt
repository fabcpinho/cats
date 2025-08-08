package com.example.cats.domain

import com.example.cats.data.repository.CatsRepository

class GetFavoriteIdForImageUseCase(
    private val repository: CatsRepository
) {
    suspend operator fun invoke(imageId: String): Int? {
        return repository.getFavoriteIdForImage(imageId)
    }
}


