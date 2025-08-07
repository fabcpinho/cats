package com.example.cats.data.database.entity

import com.example.cats.data.model.CatModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatEntityTest {

    @Test
    fun `CatEntity should be created with current timestamp`() {
        val beforeTime = System.currentTimeMillis()

        val catEntity = CatEntity(
            id = "test-id",
            url = "https://example.com/cat.jpg",
            width = 800,
            height = 600
        )

        val afterTime = System.currentTimeMillis()

        assertEquals("test-id", catEntity.id)
        assertEquals("https://example.com/cat.jpg", catEntity.url)
        assertEquals(800, catEntity.width)
        assertEquals(600, catEntity.height)
        assertTrue(catEntity.timestamp >= beforeTime)
        assertTrue(catEntity.timestamp <= afterTime)
    }

    @Test
    fun `CatEntity should be created with specific timestamp`() {
        val specificTime = 1234567890L

        val catEntity = CatEntity(
            id = "test-id",
            url = "https://example.com/cat.jpg",
            width = 800,
            height = 600,
            timestamp = specificTime
        )

        assertEquals(specificTime, catEntity.timestamp)
    }

    @Test
    fun `CatModel should convert to CatEntity correctly`() {
        val catModel = CatModel(
            id = "model-id",
            url = "https://example.com/model.jpg",
            width = 1000,
            height = 800
        )

        val catEntity = catModel.toEntity()

        assertEquals(catModel.id, catEntity.id)
        assertEquals(catModel.url, catEntity.url)
        assertEquals(catModel.width, catEntity.width)
        assertEquals(catModel.height, catEntity.height)
        assertTrue(catEntity.timestamp > 0)
    }

    @Test
    fun `CatEntity should convert to CatModel correctly`() {
        val catEntity = CatEntity(
            id = "entity-id",
            url = "https://example.com/entity.jpg",
            width = 1200,
            height = 900,
            timestamp = 1234567890L
        )

        val catModel = catEntity.toModel()

        assertEquals(catEntity.id, catModel.id)
        assertEquals(catEntity.url, catModel.url)
        assertEquals(catEntity.width, catModel.width)
        assertEquals(catEntity.height, catModel.height)
        assertTrue(catModel.breeds.isEmpty())
        assertTrue(catModel.categories.isEmpty())
    }

    @Test
    fun `conversion should be bidirectional`() {
        val originalModel = CatModel(
            id = "bidirectional-test",
            url = "https://example.com/bidirectional.jpg",
            width = 500,
            height = 400
        )

        val convertedEntity = originalModel.toEntity()
        val convertedBackModel = convertedEntity.toModel()

        assertEquals(originalModel.id, convertedBackModel.id)
        assertEquals(originalModel.url, convertedBackModel.url)
        assertEquals(originalModel.width, convertedBackModel.width)
        assertEquals(originalModel.height, convertedBackModel.height)
    }
}
