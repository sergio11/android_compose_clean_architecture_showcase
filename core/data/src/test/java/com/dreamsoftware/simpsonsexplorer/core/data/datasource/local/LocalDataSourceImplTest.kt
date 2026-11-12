package com.dreamsoftware.simpsonsexplorer.core.data.datasource.local

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.CharacterDao
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.EpisodeDao
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests the persistence orchestration of [LocalDataSourceImpl]:
 * favorites must survive a remote synchronization and timestamps are refreshed.
 */
class LocalDataSourceImplTest {

    @MockK
    private lateinit var characterDao: CharacterDao

    @MockK
    private lateinit var episodeDao: EpisodeDao

    private lateinit var localDataSource: LocalDataSourceImpl

    private val homer = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
    )

    private val marge = Character(
        id = 2,
        name = "Marge Simpson",
        status = "Alive",
        occupation = "Homemaker",
        gender = "Female",
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        localDataSource = LocalDataSourceImpl(characterDao, episodeDao, Dispatchers.Unconfined)
    }

    @Test
    fun `saveCharacters keeps local favorite flags`() = runBlocking {
        coEvery { characterDao.getFavoriteCharacters() } returns listOf(
            CharacterEntity(
                id = homer.id,
                name = homer.name,
                status = homer.status,
                occupation = homer.occupation,
                gender = homer.gender,
                isFavorite = true,
            ),
        )
        val inserted = slot<List<CharacterEntity>>()
        coEvery { characterDao.insertCharacters(capture(inserted)) } just runs

        localDataSource.saveCharacters(listOf(homer, marge))

        assertTrue(inserted.captured.first { it.id == homer.id }.isFavorite)
        assertFalse(inserted.captured.first { it.id == marge.id }.isFavorite)
        assertTrue(inserted.captured.all { it.lastUpdated > 0L })
    }

    @Test
    fun `saveEpisodes refreshes lastUpdated timestamp`() = runBlocking {
        val inserted = slot<List<EpisodeEntity>>()
        coEvery { episodeDao.insertEpisodes(capture(inserted)) } just runs
        val episode = Episode(
            id = 1,
            name = "Simpsons Roasting on an Open Fire",
            description = "Christmas special",
            season = 1,
            episodeNumber = 1,
            airDate = "1989-12-17",
        )

        localDataSource.saveEpisodes(listOf(episode))

        assertEquals(1, inserted.captured.size)
        assertTrue(inserted.captured.first().lastUpdated > 0L)
    }

    @Test
    fun `getFavoriteCharacters maps entities to domain`() = runBlocking {
        coEvery { characterDao.getFavoriteCharacters() } returns listOf(
            CharacterEntity(
                id = homer.id,
                name = homer.name,
                status = homer.status,
                occupation = homer.occupation,
                gender = homer.gender,
                isFavorite = true,
            ),
        )

        val favorites = localDataSource.getFavoriteCharacters()

        assertEquals(listOf(homer), favorites)
        coVerify(exactly = 1) { characterDao.getFavoriteCharacters() }
    }
}
