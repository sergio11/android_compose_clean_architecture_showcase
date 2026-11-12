package com.dreamsoftware.simpsonsexplorer.infra.database

import androidx.room.Room
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DaosTest {

    private lateinit var database: SimpsonsDatabase

    private val homer = CharacterEntity(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        age = 39,
        imageUrl = "https://example.com/homer.png",
        phrases = "D'oh!",
        lastUpdated = 100L,
    )

    private val episode = EpisodeEntity(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
        imageUrl = "https://example.com/episode.png",
        lastUpdated = 200L,
    )

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            SimpsonsDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `character dao inserts and reads characters`() = runBlocking {
        val dao = database.characterDao()

        dao.insertCharacters(listOf(homer))

        assertEquals(listOf(homer), dao.getAllCharacters())
        assertEquals(homer, dao.getCharacterById(1))
    }

    @Test
    fun `character dao returns null for an unknown id`() = runBlocking {
        assertNull(database.characterDao().getCharacterById(99))
    }

    @Test
    fun `character dao updates the favorite flag`() = runBlocking {
        val dao = database.characterDao()
        dao.insertCharacters(listOf(homer))

        dao.updateFavoriteStatus(id = 1, isFavorite = true)

        assertTrue(dao.getFavoriteCharacters().single().isFavorite)
        assertEquals(listOf(homer.copy(isFavorite = true)), dao.getFavoriteCharacters())
    }

    @Test
    fun `character dao replaces characters on conflict`() = runBlocking {
        val dao = database.characterDao()
        dao.insertCharacters(listOf(homer))

        dao.insertCharacters(listOf(homer.copy(name = "Homer J. Simpson")))

        assertEquals("Homer J. Simpson", dao.getCharacterById(1)?.name)
        assertEquals(1, dao.getAllCharacters().size)
    }

    @Test
    fun `episode dao inserts and reads episodes`() = runBlocking {
        val dao = database.episodeDao()

        dao.insertEpisodes(listOf(episode))

        assertEquals(listOf(episode), dao.getAllEpisodes())
        assertEquals(episode, dao.getEpisodeById(1))
    }

    @Test
    fun `episode dao returns null for an unknown id`() = runBlocking {
        assertNull(database.episodeDao().getEpisodeById(99))
    }
}
