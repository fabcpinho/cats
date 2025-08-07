package com.example.cats.data.database.converters

import androidx.room.TypeConverter
import com.example.cats.data.model.BreedModel
import kotlinx.serialization.json.Json

object BreedConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    @JvmStatic
    fun fromJson(value: String): List<BreedModel> = try {
        json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    @JvmStatic
    fun toJson(list: List<BreedModel>): String = json.encodeToString(list)
}


