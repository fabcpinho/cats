package com.example.cats.data.datasource.remote

import com.example.cats.data.api.CatApi
import com.example.cats.data.config.CatsConfig
import com.example.cats.data.model.CatModel
import retrofit2.Response

class CatsRemoteDataSource(
    private val catApi: CatApi
) {

    suspend fun searchCats(
        limit: Int = CatsConfig.DEFAULT_LIMIT,
        page: Int = 0,
        hasBreeds: Boolean = false
    ): Response<List<CatModel>> {
        return catApi.searchImages(
            apiKey = CatsConfig.API_KEY,
            limit = limit,
            page = page,
            size = CatsConfig.DEFAULT_SIZE,
            mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
            format = CatsConfig.DEFAULT_FORMAT,
            order = CatsConfig.DEFAULT_ORDER,
            hasBreeds = hasBreeds
        )
    }

    suspend fun getBreeds(
        limit: Int = CatsConfig.DEFAULT_LIMIT,
        page: Int = 0
    ): Response<List<CatModel>> {
        return catApi.getBreeds(
            apiKey = CatsConfig.API_KEY,
            limit = limit,
            page = page
        )
    }

    suspend fun getCatsWithBreeds(
        limit: Int = CatsConfig.DEFAULT_LIMIT,
        page: Int = 0
    ): Response<List<CatModel>> {
        return searchCats(
            limit = limit,
            page = page,
            hasBreeds = true
        )
    }
}