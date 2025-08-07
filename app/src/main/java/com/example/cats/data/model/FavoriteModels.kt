package com.example.cats.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AddFavoriteRequest(
    val image_id: String,
    val sub_id: String? = null
)

@Serializable
data class FavoriteResponse(
    val id: Int,
    val message: String? = null
)

@Serializable
data class FavoriteItem(
    val id: Int,
    val image_id: String,
    val sub_id: String? = null
)


