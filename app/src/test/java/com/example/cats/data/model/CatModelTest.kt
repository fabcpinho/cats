package com.example.cats.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatModelTest {

    @Test
    fun `CatModel should be created with valid data`() {
        val breeds = listOf(
            BreedModel(
                id = "abys",
                name = "Abyssinian",
                temperament = "Active, Energetic",
                description = "The Abyssinian is a breed of domestic shorthaired cat with a distinctive ticked tabby coat.",
                origin = "Egypt",
                life_span = "14 - 15",
                wikipedia_url = "https://en.wikipedia.org/wiki/Abyssinian_cat"
            )
        )

        val categories = listOf(
            CategoryModel(id = 1, name = "boxes")
        )

        val catModel = CatModel(
            id = "test-id",
            url = "https://example.com/cat.jpg",
            width = 800,
            height = 600,
            breeds = breeds,
            categories = categories
        )

        assertEquals("test-id", catModel.id)
        assertEquals("https://example.com/cat.jpg", catModel.url)
        assertEquals(800, catModel.width)
        assertEquals(600, catModel.height)
        assertEquals(1, catModel.breeds.size)
        assertEquals("Abyssinian", catModel.breeds[0].name)
        assertEquals(1, catModel.categories.size)
        assertEquals("boxes", catModel.categories[0].name)
    }

    @Test
    fun `CatModel should be created with empty breeds and categories`() {
        val catModel = CatModel(
            id = "test-id",
            url = "https://example.com/cat.jpg",
            width = 800,
            height = 600
        )

        assertEquals("test-id", catModel.id)
        assertEquals("https://example.com/cat.jpg", catModel.url)
        assertTrue(catModel.breeds.isEmpty())
        assertTrue(catModel.categories.isEmpty())
    }

    @Test
    fun `BreedModel should be created with all optional fields null`() {
        val breedModel = BreedModel(
            id = "test-breed",
            name = "Test Breed"
        )

        assertEquals("test-breed", breedModel.id)
        assertEquals("Test Breed", breedModel.name)
        assertNull(breedModel.temperament)
        assertNull(breedModel.description)
        assertNull(breedModel.origin)
        assertNull(breedModel.life_span)
        assertNull(breedModel.wikipedia_url)
    }

    @Test
    fun `CategoryModel should be created correctly`() {
        val categoryModel = CategoryModel(
            id = 5,
            name = "sleep"
        )

        assertEquals(5, categoryModel.id)
        assertEquals("sleep", categoryModel.name)
    }
}
