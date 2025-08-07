package com.example.cats.data.datasource.remote

import com.example.cats.data.api.CatApi
import com.example.cats.data.config.CatsConfig
import com.example.cats.data.model.AddFavoriteRequest
import com.example.cats.data.model.FavoriteResponse
import com.example.cats.data.model.FavoriteItem
import com.example.cats.data.model.CatModel

class CatsRemoteDataSource(
    private val catApi: CatApi
) {
    suspend fun searchCats(
        limit: Int = CatsConfig.DEFAULT_LIMIT,
        page: Int = 0,
        hasBreeds: Boolean = true
    ): List<CatModel> {
        return catApi.searchImages(
            apiKey = CatsConfig.API_KEY,
            limit = limit,
            page = page,
            size = CatsConfig.DEFAULT_SIZE,
            mimeTypes = CatsConfig.DEFAULT_MIME_TYPE,
            format = CatsConfig.DEFAULT_FORMAT,
            order = CatsConfig.DEFAULT_ORDER,
            hasBreeds = hasBreeds,
            includeBreeds = true
        )
    }
}

class FavoritesRemoteDataSource(
    private val catApi: CatApi
) {
    suspend fun addFavorite(imageId: String, subId: String?): FavoriteResponse {
        return catApi.addFavorite(
            apiKey = CatsConfig.API_KEY,
            body = AddFavoriteRequest(image_id = imageId, sub_id = subId)
        )
    }

    suspend fun deleteFavorite(favoriteId: Int) {
        catApi.deleteFavorite(
            apiKey = CatsConfig.API_KEY,
            favoriteId = favoriteId
        )
    }

    suspend fun listFavorites(subId: String?): List<FavoriteItem> {
        return catApi.listFavorites(
            apiKey = CatsConfig.API_KEY,
            subId = subId
        )
    }
}