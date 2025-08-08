package com.example.cats.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CatModel(
    val id: String,
    val url: String,
    val width: Int,
    val height: Int,
    val breeds: List<BreedModel> = emptyList(),
    val categories: List<CategoryModel> = emptyList(),
    val isFavorite: Boolean = false
)

@Serializable
data class BreedModel(
    val id: String,
    val name: String,
    val temperament: String? = null,
    val description: String? = null,
    val origin: String? = null,
    val life_span: String? = null,
    val wikipedia_url: String? = null,
    val weight: WeightModel? = null
)

@Serializable
data class CategoryModel(
    val id: Int,
    val name: String
)

@Serializable
data class WeightModel(
    val imperial: String? = null,
    val metric: String? = null
)