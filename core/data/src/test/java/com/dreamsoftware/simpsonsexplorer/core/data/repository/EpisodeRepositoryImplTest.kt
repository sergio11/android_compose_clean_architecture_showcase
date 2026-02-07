package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Tests for EpisodeRepositoryImpl
 * Verifies that technical exceptions are correctly mapped to domain errors (ROP)
 * and that repositories use BaseRepository helpers with single exit point.
 */
class EpisodeRepositoryImplTest {

    @MockK
    private lateinit var remoteDataSource: RemoteDataSource

    @MockK
    private lateinit var localDataSource: LocalDataSource

    @MockK
    private lateinit var memoryDataSource: MemoryDataSource

    private lateinit var repository: EpisodeRepository

    private val testEpisode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
        characters = listOf("Homer Simpson", "Marge Simpson")
    )

    private val testEpisodes = listOf(
        testEpisode,
        Episode(
            id = 2,
            name = "Bart the Genius",
            description = "Bart swaps his IQ test with Martin's.",
            season = 1,
            episodeNumber = 2,
            airDate = "1990-01-14",
            characters = listOf("Bart Simpson")
        )
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        repository = EpisodeRepositoryImpl(
            remoteDataSource,
            localDataSource,
            memoryDataSource
        )
    }

    @Test
    fun `getAllEpisodes returns from memory when available`() = runBlocking {
        every { memoryDataSource.get("all_episodes") } returns testEpisodes

        val result = repository.getAllEpisodes()

        assertTrue(result is Result.Success)
        assertEquals(testEpisodes, (result as Result.Success).value)
    }

    @Test
    fun `getAllEpisodes returns from local when memory misses`() = runBlocking {
        every { memoryDataSource.get("all_episodes") } returns null
        coEvery { localDataSource.getAllEpisodes() } returns testEpisodes
        every { memoryDataSource.put("all_episodes", testEpisodes) } just runs

        val result = repository.getAllEpisodes()

        assertTrue(result is Result.Success)
        assertEquals(testEpisodes, (result as Result.Success).value)
        coVerify { localDataSource.getAllEpisodes() }
        verify { memoryDataSource.put("all_episodes", testEpisodes) }
    }

    @Test
    fun `getAllEpisodes fetches from remote when local is empty`() = runBlocking {
        every { memoryDataSource.get("all_episodes") } returns null
        coEvery { localDataSource.getAllEpisodes() } returns emptyList()
        coEvery { remoteDataSource.getEpisodes() } returns testEpisodes
        coEvery { localDataSource.saveEpisodes(testEpisodes) } just runs
        every { memoryDataSource.put("all_episodes", testEpisodes) } just runs

        val result = repository.getAllEpisodes()

        assertTrue(result is Result.Success)
        assertEquals(testEpisodes, (result as Result.Success).value)
        coVerify { remoteDataSource.getEpisodes() }
        coVerify { localDataSource.saveEpisodes(testEpisodes) }
    }

    @Test
    fun `getAllEpisodes returns NetworkUnavailable on IOException`() = runBlocking {
        every { memoryDataSource.get("all_episodes") } returns null
        coEvery { localDataSource.getAllEpisodes() } returns emptyList()
        coEvery { remoteDataSource.getEpisodes() } throws IOException("No connection")

        val result = repository.getAllEpisodes()

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `getEpisodeById returns from memory when available`() = runBlocking {
        every { memoryDataSource.get("episode_1") } returns testEpisode

        val result = repository.getEpisodeById(1)

        assertTrue(result is Result.Success)
        assertEquals(testEpisode, (result as Result.Success).value)
        coVerify(exactly = 0) { localDataSource.getEpisodeById(any()) }
        coVerify(exactly = 0) { remoteDataSource.getEpisodeById(any()) }
    }

    @Test
    fun `getEpisodeById returns from local when memory misses`() = runBlocking {
        every { memoryDataSource.get("episode_1") } returns null
        coEvery { localDataSource.getEpisodeById(1) } returns testEpisode
        every { memoryDataSource.put("episode_1", testEpisode) } just runs

        val result = repository.getEpisodeById(1)

        assertTrue(result is Result.Success)
        assertEquals(testEpisode, (result as Result.Success).value)
        coVerify { localDataSource.getEpisodeById(1) }
        verify { memoryDataSource.put("episode_1", testEpisode) }
    }

    @Test
    fun `getEpisodeById fetches from remote when local misses`() = runBlocking {
        every { memoryDataSource.get("episode_1") } returns null
        coEvery { localDataSource.getEpisodeById(1) } returns null
        coEvery { remoteDataSource.getEpisodeById(1) } returns testEpisode
        coEvery { localDataSource.saveEpisodes(listOf(testEpisode)) } just runs
        every { memoryDataSource.put("episode_1", testEpisode) } just runs

        val result = repository.getEpisodeById(1)

        assertTrue(result is Result.Success)
        assertEquals(testEpisode, (result as Result.Success).value)
        coVerify { remoteDataSource.getEpisodeById(1) }
        coVerify { localDataSource.saveEpisodes(listOf(testEpisode)) }
    }

    @Test
    fun `getEpisodeById returns NotFound when remote returns null`() = runBlocking {
        every { memoryDataSource.get("episode_1") } returns null
        coEvery { localDataSource.getEpisodeById(1) } returns null
        coEvery { remoteDataSource.getEpisodeById(1) } returns null

        val result = repository.getEpisodeById(1)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NotFound, (result as Result.Failure).error)
    }

    @Test
    fun `getEpisodeById returns NetworkUnavailable on IOException`() = runBlocking {
        every { memoryDataSource.get("episode_1") } returns null
        coEvery { localDataSource.getEpisodeById(1) } returns null
        coEvery { remoteDataSource.getEpisodeById(1) } throws IOException("No connection")

        val result = repository.getEpisodeById(1)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `syncEpisodes fetches from remote and saves locally`() = runBlocking {
        coEvery { remoteDataSource.getEpisodes() } returns testEpisodes
        coEvery { localDataSource.saveEpisodes(testEpisodes) } just runs
        every { memoryDataSource.put("all_episodes", testEpisodes) } just runs

        val result = repository.syncEpisodes()

        assertTrue(result is Result.Success)
        coVerify { remoteDataSource.getEpisodes() }
        coVerify { localDataSource.saveEpisodes(testEpisodes) }
    }

    @Test
    fun `syncEpisodes returns error when remote throws IOException`() = runBlocking {
        coEvery { remoteDataSource.getEpisodes() } throws IOException("No connection")

        val result = repository.syncEpisodes()

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }
}
