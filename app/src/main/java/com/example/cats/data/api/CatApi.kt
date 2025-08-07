package com.example.cats.data.api

import com.example.cats.data.config.CatsConfig.DEFAULT_FORMAT
import com.example.cats.data.config.CatsConfig.DEFAULT_LIMIT
import com.example.cats.data.config.CatsConfig.DEFAULT_MIME_TYPE
import com.example.cats.data.config.CatsConfig.DEFAULT_ORDER
import com.example.cats.data.config.CatsConfig.DEFAULT_SIZE
import com.example.cats.data.model.CatModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CatApi {

    @GET("images/search")
    suspend fun searchImages(
        @Header("x-api-key") apiKey: String,
        @Query("limit") limit: Int = DEFAULT_LIMIT,
        @Query("page") page: Int = 0,
        @Query("size") size: String = DEFAULT_SIZE,
        @Query("mime_types") mimeTypes: String = DEFAULT_MIME_TYPE,
        @Query("format") format: String = DEFAULT_FORMAT,
        @Query("order") order: String = DEFAULT_ORDER,
        @Query("has_breeds") hasBreeds: Boolean = true
    ): Response<List<CatModel>>
}
