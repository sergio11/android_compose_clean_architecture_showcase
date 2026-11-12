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

@OptIn(ExperimentalCoroutinesApi::class)
class GetEpisodeDetailUseCaseTest {

    @MockK
    private lateinit var episodeRepository: EpisodeRepository

    private lateinit var useCase: GetEpisodeDetailUseCase

    private val testEpisode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetEpisodeDetailUseCase(episodeRepository, Dispatchers.IO)
    }

    @Test
    fun `execute returns success with episode`() = runTest {
        coEvery { episodeRepository.getEpisodeById(1) } returns Result.Success(testEpisode)

        val result = useCase.execute(1)

        assertTrue(result is Result.Success)
        assertEquals(testEpisode, (result as Result.Success).value)
    }

    @Test
    fun `execute returns not found when episode missing`() = runTest {
        coEvery { episodeRepository.getEpisodeById(999) } returns Result.Failure(DomainError.NotFound)

        val result = useCase.execute(999)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NotFound, (result as Result.Failure).error)
    }
}
