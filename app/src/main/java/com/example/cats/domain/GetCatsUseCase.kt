package com.example.cats.domain

import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import kotlinx.coroutines.flow.Flow

class GetCatsUseCase(
    private val repository: CatsRepository
) {
    operator fun invoke(
        limit: Int = 20,
        page: Int = 0,
        forceRefresh: Boolean = false
    ): Flow<Result<List<CatModel>>> {
        return repository.getCats(limit, page, forceRefresh)
    }
}
