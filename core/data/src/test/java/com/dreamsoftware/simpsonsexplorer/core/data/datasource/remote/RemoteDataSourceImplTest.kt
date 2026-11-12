package com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote

import com.dreamsoftware.simpsonsexplorer.infra.network.SimpsonsApiService
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.PaginatedResponse
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Verifies that the remote data source aggregates every API page when no
 * page is requested and keeps single-page access available.
 */
class RemoteDataSourceImplTest {

    @MockK
    private lateinit var apiService: SimpsonsApiService

    private lateinit var remoteDataSource: RemoteDataSourceImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        remoteDataSource = RemoteDataSourceImpl(apiService, Dispatchers.Unconfined)
    }

    @Test
    fun `getCharacters without page fetches every page`() = runBlocking {
        coEvery { apiService.getCharacters(1) } returns PaginatedResponse(
            count = 3,
            pages = 2,
            results = listOf(characterDto(1), characterDto(2)),
        )
        coEvery { apiService.getCharacters(2) } returns PaginatedResponse(
            count = 3,
            pages = 2,
            results = listOf(characterDto(3)),
        )

        val characters = remoteDataSource.getCharacters(null)

        assertEquals(listOf(1, 2, 3), characters.map { it.id })
        coVerify(exactly = 1) { apiService.getCharacters(1) }
        coVerify(exactly = 1) { apiService.getCharacters(2) }
    }

    @Test
    fun `getCharacters with page fetches only that page`() = runBlocking {
        coEvery { apiService.getCharacters(3) } returns PaginatedResponse(
            count = 60,
            pages = 60,
            results = listOf(characterDto(41), characterDto(42)),
        )

        val characters = remoteDataSource.getCharacters(3)

        assertEquals(listOf(41, 42), characters.map { it.id })
        coVerify(exactly = 0) { apiService.getCharacters(1) }
        coVerify(exactly = 0) { apiService.getCharacters(2) }
    }

    @Test
    fun `getEpisodes without page fetches every page`() = runBlocking {
        coEvery { apiService.getEpisodes(1) } returns PaginatedResponse(
            count = 2,
            pages = 2,
            results = listOf(episodeDto(1)),
        )
        coEvery { apiService.getEpisodes(2) } returns PaginatedResponse(
            count = 2,
            pages = 2,
            results = listOf(episodeDto(2)),
        )

        val episodes = remoteDataSource.getEpisodes(null)

        assertEquals(listOf(1, 2), episodes.map { it.id })
    }

    private fun characterDto(id: Int) = CharacterDto(
        id = id,
        name = "Character $id",
        status = "Alive",
        occupation = "Unknown",
        gender = "Unknown",
        portraitPath = "/character/$id.webp",
    )

    private fun episodeDto(id: Int) = EpisodeDto(
        id = id,
        name = "Episode $id",
        synopsis = "Synopsis $id",
        season = 1,
        episodeNumber = id,
        airdate = "1990-01-01",
        imagePath = "/episode/$id.webp",
    )
}
