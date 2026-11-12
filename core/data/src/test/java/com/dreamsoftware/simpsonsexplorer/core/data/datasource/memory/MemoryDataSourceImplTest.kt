package com.dreamsoftware.simpsonsexplorer.core.data.datasource.memory

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import com.dreamsoftware.simpsonsexplorer.infra.cache.MemoryDataSource as InfraMemoryCache

class MemoryDataSourceImplTest {

    private lateinit var cache: InfraMemoryCache<String, Any>
    private lateinit var memoryDataSource: MemoryDataSourceImpl

    private val character = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
    )

    private val episode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Christmas special",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
    )

    @Before
    fun setUp() {
        cache = mockk()
        every { cache.put(any(), any()) } just runs
        memoryDataSource = MemoryDataSourceImpl(cache)
    }

    @Test
    fun `get delegates to the underlying cache`() {
        every { cache.get("key") } returns "value"

        assertEquals("value", memoryDataSource.get("key"))
    }

    @Test
    fun `put delegates to the underlying cache`() {
        memoryDataSource.put("key", "value")

        verify { cache.put("key", "value") }
    }

    @Test
    fun `characters are stored with the characters prefix`() {
        every { cache.get("characters_page_1") } returns listOf(character)

        memoryDataSource.putCharacters("page_1", listOf(character))

        verify { cache.put("characters_page_1", listOf(character)) }
        assertEquals(listOf(character), memoryDataSource.getCharacters("page_1"))
    }

    @Test
    fun `getCharacters returns null when the cached value is not a character list`() {
        every { cache.get("characters_page_1") } returns "not a list"

        assertNull(memoryDataSource.getCharacters("page_1"))
    }

    @Test
    fun `character is stored with the character prefix`() {
        every { cache.get("character_1") } returns character

        memoryDataSource.putCharacter(character)

        verify { cache.put("character_1", character) }
        assertEquals(character, memoryDataSource.getCharacter(1))
    }

    @Test
    fun `getCharacter returns null when the cached value has another type`() {
        every { cache.get("character_1") } returns episode

        assertNull(memoryDataSource.getCharacter(1))
    }

    @Test
    fun `episodes are stored with the episodes prefix`() {
        every { cache.get("episodes_page_1") } returns listOf(episode)

        memoryDataSource.putEpisodes("page_1", listOf(episode))

        verify { cache.put("episodes_page_1", listOf(episode)) }
        assertEquals(listOf(episode), memoryDataSource.getEpisodes("page_1"))
    }

    @Test
    fun `getEpisodes returns null when the cached value is not an episode list`() {
        every { cache.get("episodes_page_1") } returns "not a list"

        assertNull(memoryDataSource.getEpisodes("page_1"))
    }

    @Test
    fun `episode is stored with the episode prefix`() {
        every { cache.get("episode_1") } returns episode

        memoryDataSource.putEpisode(episode)

        verify { cache.put("episode_1", episode) }
        assertEquals(episode, memoryDataSource.getEpisode(1))
    }

    @Test
    fun `getEpisode returns null when the cached value has another type`() {
        every { cache.get("episode_1") } returns character

        assertNull(memoryDataSource.getEpisode(1))
    }

    @Test
    fun `clear delegates to the underlying cache`() {
        every { cache.clear() } returns Unit

        memoryDataSource.clear()

        verify { cache.clear() }
    }
}
