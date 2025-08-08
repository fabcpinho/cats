package com.example.cats.domain

import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteCatsUseCase(
    private val repository: CatsRepository
) {
    operator fun invoke(): Flow<List<CatModel>> = repository.observeFavoriteCats()
}


