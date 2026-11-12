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
import kotlinx.coroutines.flow.first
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
        airDate = "1989-12-17",
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        viewModel = EpisodeListViewModel(
            getEpisodesUseCase,
            syncEpisodesUseCase,
            errorMessageMapper,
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
                onFailure = any(),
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
                onFailure = capture(failureSlot),
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(EpisodeListEvent.LoadEpisodes)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `refreshEpisodes success reloads the list`() = runTest {
        val episodes = listOf(testEpisode)
        val getSlot = slot<(List<Episode>) -> Unit>()
        coEvery { getEpisodesUseCase(Unit, capture(getSlot), any()) } answers {
            getSlot.captured(episodes)
        }
        val syncSlot = slot<(Unit) -> Unit>()
        coEvery { syncEpisodesUseCase(Unit, capture(syncSlot), any()) } answers {
            syncSlot.captured(Unit)
        }

        viewModel.processEvent(EpisodeListEvent.RefreshEpisodes)

        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(episodes, viewModel.state.value.episodes)
    }

    @Test
    fun `refreshEpisodes failure exposes the mapped error`() = runTest {
        val error = DomainError.ServerError
        val failureSlot = slot<(DomainError) -> Unit>()
        coEvery { syncEpisodesUseCase(Unit, any(), capture(failureSlot)) } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns "Server error"

        viewModel.processEvent(EpisodeListEvent.RefreshEpisodes)

        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals("Server error", viewModel.state.value.error)
    }

    @Test
    fun `navigateToDetail emits a navigation effect`() = runTest {
        viewModel.processEvent(EpisodeListEvent.NavigateToDetail(9))

        val effect = viewModel.effect.first()
        assertTrue(effect is EpisodeListEffect.NavigateToDetail)
        assertEquals(9, (effect as EpisodeListEffect.NavigateToDetail).episodeId)
    }

    @Test
    fun `onAppear loads episodes`() = runTest {
        val episodes = listOf(testEpisode)
        val successSlot = slot<(List<Episode>) -> Unit>()
        coEvery { getEpisodesUseCase(Unit, capture(successSlot), any()) } answers {
            successSlot.captured(episodes)
        }

        viewModel.onAppear()

        assertEquals(episodes, viewModel.state.value.episodes)
    }
}
