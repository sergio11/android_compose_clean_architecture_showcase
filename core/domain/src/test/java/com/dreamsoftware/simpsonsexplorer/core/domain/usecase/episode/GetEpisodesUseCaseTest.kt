package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetEpisodesUseCase
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetEpisodesUseCaseTest {

    @MockK
    private lateinit var episodeRepository: EpisodeRepository

    private lateinit var useCase: GetEpisodesUseCase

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
        useCase = GetEpisodesUseCase(episodeRepository, Dispatchers.IO)
    }

    @Test
    fun `invoke calls onSuccess when repository returns episodes`() = runTest {
        coEvery { episodeRepository.getAllEpisodes() } returns Result.Success(testEpisodes)

        var capturedResult: List<Episode>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(testEpisodes, capturedResult)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository returns network error`() = runTest {
        coEvery { episodeRepository.getAllEpisodes() } returns Result.Failure(DomainError.NetworkUnavailable)

        var capturedResult: List<Episode>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NetworkUnavailable, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository returns server error`() = runTest {
        coEvery { episodeRepository.getAllEpisodes() } returns Result.Failure(DomainError.ServerError)

        var capturedResult: List<Episode>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.ServerError, capturedError)
    }

    @Test
    fun `invoke calls onSuccess with empty list when repository returns empty`() = runTest {
        coEvery { episodeRepository.getAllEpisodes() } returns Result.Success(emptyList())

        var capturedResult: List<Episode>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertTrue(capturedResult?.isEmpty() == true)
        assertEquals(null, capturedError)
    }
}
