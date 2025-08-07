package com.example.cats.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int, // favourite_id from API
    val imageId: String,
    val subId: String?
)


