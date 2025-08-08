package com.example.cats.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.cats.data.model.BreedModel
import com.example.cats.data.model.CatModel

@Entity(tableName = "cats")
data class CatEntity(
    @PrimaryKey
    val id: String,
    val url: String,
    val width: Int,
    val height: Int,
    val breeds: List<BreedModel> = emptyList(),
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

fun CatModel.toEntity(): CatEntity {
    return CatEntity(
        id = id,
        url = url,
        width = width,
        height = height,
        breeds = breeds,
        isFavorite = isFavorite
    )
}

fun CatEntity.toModel(): CatModel {
    return CatModel(
        id = id,
        url = url,
        width = width,
        height = height,
        breeds = breeds,
        isFavorite = isFavorite
    )
}
