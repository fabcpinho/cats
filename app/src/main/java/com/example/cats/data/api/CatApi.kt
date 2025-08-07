package com.example.cats.data.api

import com.example.cats.data.model.CatModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CatApi {

    @GET("images/search")
    suspend fun searchImages(
        @Header("x-api-key") apiKey: String,
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int = 0,
        @Query("size") size: String = "med",
        @Query("mime_types") mimeTypes: String = "jpg",
        @Query("format") format: String = "json",
        @Query("order") order: String = "RANDOM",
        @Query("has_breeds") hasBreeds: Boolean = false
    ): Response<List<CatModel>>

    @GET("breeds")
    suspend fun getBreeds(
        @Header("x-api-key") apiKey: String,
        @Query("limit") limit: Int = 20,
        @Query("page") page: Int = 0
    ): Response<List<CatModel>>
}
