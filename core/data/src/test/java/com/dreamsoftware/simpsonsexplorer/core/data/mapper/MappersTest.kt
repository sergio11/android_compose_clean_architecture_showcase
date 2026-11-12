package com.dreamsoftware.simpsonsexplorer.core.data.mapper

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    private val imageBaseUrl = "https://cdn.thesimpsonsapi.com/500"

    @Test
    fun `character dto maps to domain with cdn image url`() {
        val dto = CharacterDto(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            age = 39,
            portraitPath = "/character/1.webp",
            phrases = listOf("D'oh!"),
        )

        val character = dto.toDomain()

        assertEquals(1, character.id)
        assertEquals("Homer Simpson", character.name)
        assertEquals("$imageBaseUrl/character/1.webp", character.imageUrl)
        assertEquals(listOf("D'oh!"), character.phrases)
    }

    @Test
    fun `character dto with blank portrait maps to empty image url`() {
        val character = CharacterDto(id = 2, name = "Marge Simpson").toDomain()

        assertEquals("", character.imageUrl)
    }

    @Test
    fun `character entity maps to domain and splits phrases`() {
        val entity = CharacterEntity(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            phrases = "D'oh!\u001FMmm...",
            imageUrl = "$imageBaseUrl/character/1.webp",
        )

        val character = entity.toDomain()

        assertEquals(listOf("D'oh!", "Mmm..."), character.phrases)
        assertEquals(entity.imageUrl, character.imageUrl)
    }

    @Test
    fun `character domain maps to entity and joins phrases`() {
        val character = Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            phrases = listOf("D'oh!", "Mmm..."),
        )

        val entity = character.toEntity(lastUpdated = 123L)

        assertEquals("D'oh!\u001FMmm...", entity.phrases)
        assertEquals(123L, entity.lastUpdated)
    }

    @Test
    fun `episode dto maps to domain`() {
        val dto = EpisodeDto(
            id = 1,
            name = "Simpsons Roasting on an Open Fire",
            synopsis = "Homer discovers he won't be getting a Christmas bonus.",
            season = 1,
            episodeNumber = 1,
            airdate = "1989-12-17",
            imagePath = "/episode/1.webp",
        )

        val episode = dto.toDomain()

        assertEquals("Homer discovers he won't be getting a Christmas bonus.", episode.description)
        assertEquals("1989-12-17", episode.airDate)
        assertEquals("$imageBaseUrl/episode/1.webp", episode.imageUrl)
    }

    @Test
    fun `episode entity and domain round trip`() {
        val episode = Episode(
            id = 1,
            name = "Simpsons Roasting on an Open Fire",
            description = "Homer discovers he won't be getting a Christmas bonus.",
            season = 1,
            episodeNumber = 1,
            airDate = "1989-12-17",
            imageUrl = "$imageBaseUrl/episode/1.webp",
        )

        val entity = episode.toEntity(lastUpdated = 456L)
        val restored = entity.toDomain()

        assertEquals(episode, restored)
        assertEquals(456L, entity.lastUpdated)
    }

    @Test
    fun `episode entity maps to domain`() {
        val entity = EpisodeEntity(
            id = 2,
            name = "Bart the Genius",
            description = "Bart swaps his IQ test with Martin's.",
            season = 1,
            episodeNumber = 2,
            airDate = "1990-01-14",
        )

        assertEquals("Bart the Genius", entity.toDomain().name)
    }
}
