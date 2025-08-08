package com.example.cats.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.cats.data.database.entity.CatEntity
import com.example.cats.data.database.entity.FavoriteEntity

data class CatAndFavorite(
    @Embedded val cat: CatEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "imageId"
    )
    val favorite: FavoriteEntity?
)


