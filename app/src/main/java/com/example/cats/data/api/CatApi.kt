package com.example.cats.data.api

import com.example.cats.data.config.CatsConfig.DEFAULT_FORMAT
import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.config.CatsConfig.DEFAULT_MIME_TYPE
import com.example.cats.data.config.CatsConfig.DEFAULT_ORDER
import com.example.cats.data.config.CatsConfig.DEFAULT_SIZE
import com.example.cats.data.model.AddFavoriteRequest
import com.example.cats.data.model.CatModel
import com.example.cats.data.model.FavoriteResponse
import com.example.cats.data.model.FavoriteItem
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CatApi {

    @GET("images/search")
    suspend fun searchImages(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int = DEFAULT_LIMIT,
        @Query("page") page: Int = 0,
        @Query("size") size: String = DEFAULT_SIZE,
        @Query("mime_types") mimeTypes: String = DEFAULT_MIME_TYPE,
        @Query("format") format: String = DEFAULT_FORMAT,
        @Query("order") order: String = DEFAULT_ORDER,
        @Query("has_breeds") hasBreeds: Boolean = true,
        @Query("include_breeds") includeBreeds: Boolean = true
    ): List<CatModel>

    @POST("favourites")
    suspend fun addFavorite(
        @Header("x-api-key") apiKey: String,
        @Body body: AddFavoriteRequest
    ): FavoriteResponse

    @DELETE("favourites/{favourite_id}")
    suspend fun deleteFavorite(
        @Header("x-api-key") apiKey: String,
        @Path("favourite_id") favoriteId: Int
    )

    @GET("favourites")
    suspend fun listFavorites(
        @Header("x-api-key") apiKey: String,
        @Query("sub_id") subId: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("page") page: Int = 0
    ): List<FavoriteItem>
}
