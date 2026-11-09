package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.GetEpisodesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.SyncEpisodesUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class EpisodeListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getEpisodesUseCase: GetEpisodesUseCase

    @MockK
    private lateinit var syncEpisodesUseCase: SyncEpisodesUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: EpisodeListViewModel

    private val testEpisode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17"
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        viewModel = EpisodeListViewModel(
            getEpisodesUseCase,
            syncEpisodesUseCase,
            errorMessageMapper
        )
    }

    @Test
    fun `loadEpisodes success updates state with episodes`() = runTest {
        val episodes = listOf(testEpisode)
        val successSlot = slot<(List<Episode>) -> Unit>()

        coEvery {
            getEpisodesUseCase(
                params = Unit,
                onSuccess = capture(successSlot),
                onFailure = any()
            )
        } answers {
            successSlot.captured(episodes)
        }

        viewModel.processEvent(EpisodeListEvent.LoadEpisodes)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(episodes, viewModel.state.value.episodes)
        assertTrue(viewModel.state.value.error == null)
    }

    @Test
    fun `loadEpisodes failure updates state with error`() = runTest {
        val error = DomainError.NetworkUnavailable
        val errorMessage = "Network Error"
        val failureSlot = slot<(DomainError) -> Unit>()

        coEvery {
            getEpisodesUseCase(
                params = Unit,
                onSuccess = any(),
                onFailure = capture(failureSlot)
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(EpisodeListEvent.LoadEpisodes)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }
}
