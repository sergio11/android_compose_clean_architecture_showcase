package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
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
class SyncEpisodesUseCaseTest {

    @MockK
    private lateinit var episodeRepository: EpisodeRepository

    private lateinit var useCase: SyncEpisodesUseCase

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = SyncEpisodesUseCase(episodeRepository, Dispatchers.IO)
    }

    @Test
    fun `execute returns success when repository syncs`() = runTest {
        coEvery { episodeRepository.syncEpisodes() } returns Result.Success(Unit)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `execute propagates repository failure`() = runTest {
        coEvery { episodeRepository.syncEpisodes() } returns Result.Failure(DomainError.ServerError)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.ServerError, (result as Result.Failure).error)
    }
}
