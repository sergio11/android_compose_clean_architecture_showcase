package com.dreamsoftware.simpsonsexplorer.infra.network.dto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DtosTest {

    private val character = CharacterDto(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        age = 39,
        portraitPath = "/homer.png",
        description = "Loves donuts",
        phrases = listOf("D'oh!"),
    )

    private val episode = EpisodeDto(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        synopsis = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airdate = "1989-12-17",
        imagePath = "/episode.png",
    )

    private val paginated = PaginatedResponse(
        count = 1,
        pages = 1,
        results = listOf(character),
    )

    @Test
    fun `character dto exposes its components`() {
        val (id, name, status, occupation, gender, age, portraitPath, description, phrases) = character

        assertEquals(1, id)
        assertEquals("Homer Simpson", name)
        assertEquals("Alive", status)
        assertEquals("Safety Inspector", occupation)
        assertEquals("Male", gender)
        assertEquals(39, age)
        assertEquals("/homer.png", portraitPath)
        assertEquals("Loves donuts", description)
        assertEquals(listOf("D'oh!"), phrases)
    }

    @Test
    fun `character dto supports copy and equality`() {
        val copy = character.copy(name = "Homer")

        assertEquals("Homer", copy.name)
        assertEquals(character.id, copy.id)
        assertNotEquals(character, copy)
        assertEquals(character, character.copy())
        assertEquals(character.hashCode(), character.copy().hashCode())
        assertTrue(character.toString().contains("Homer Simpson"))
    }

    @Test
    fun `character dto applies defaults`() {
        val minimal = CharacterDto(id = 2, name = "Bart")

        assertEquals("Unknown", minimal.status)
        assertEquals("Unknown", minimal.occupation)
        assertEquals("Unknown", minimal.gender)
        assertEquals(null, minimal.age)
        assertEquals("", minimal.portraitPath)
        assertEquals("", minimal.description)
        assertTrue(minimal.phrases.isEmpty())
    }

    @Test
    fun `episode dto exposes its components`() {
        val (id, name, synopsis, season, episodeNumber, airdate, imagePath) = episode

        assertEquals(1, id)
        assertEquals("Simpsons Roasting on an Open Fire", name)
        assertEquals("Homer discovers he won't be getting a Christmas bonus.", synopsis)
        assertEquals(1, season)
        assertEquals(1, episodeNumber)
        assertEquals("1989-12-17", airdate)
        assertEquals("/episode.png", imagePath)
    }

    @Test
    fun `episode dto supports copy and equality`() {
        val copy = episode.copy(season = 2)

        assertEquals(2, copy.season)
        assertNotEquals(episode, copy)
        assertEquals(episode, episode.copy())
        assertEquals(episode.hashCode(), episode.copy().hashCode())
        assertTrue(episode.toString().contains("Simpsons Roasting"))
    }

    @Test
    fun `episode dto applies defaults`() {
        val minimal = EpisodeDto(id = 3, name = "Bart the Genius", season = 1, episodeNumber = 2)

        assertEquals("", minimal.synopsis)
        assertEquals("", minimal.airdate)
        assertEquals("", minimal.imagePath)
    }

    @Test
    fun `paginated response exposes its components`() {
        val (count, pages, results) = paginated

        assertEquals(1, count)
        assertEquals(1, pages)
        assertEquals(listOf(character), results)
    }

    @Test
    fun `paginated response supports copy and equality`() {
        val copy = paginated.copy(count = 5)

        assertEquals(5, copy.count)
        assertNotEquals(paginated, copy)
        assertEquals(paginated, paginated.copy())
        assertEquals(paginated.hashCode(), paginated.copy().hashCode())
        assertTrue(paginated.toString().contains("results"))
    }

    @Test
    fun `paginated response applies defaults`() {
        val empty = PaginatedResponse<CharacterDto>()

        assertEquals(0, empty.count)
        assertEquals(0, empty.pages)
        assertTrue(empty.results.isEmpty())
    }
}
