package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import androidx.lifecycle.SavedStateHandle
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.GetEpisodeDetailUseCase
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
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
class EpisodeDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getEpisodeDetailUseCase: GetEpisodeDetailUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: EpisodeDetailViewModel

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
        val savedStateHandle = SavedStateHandle(
            mapOf(SimpsonDestination.ARG_EPISODE_ID to 1),
        )
        viewModel = EpisodeDetailViewModel(
            savedStateHandle,
            getEpisodeDetailUseCase,
            errorMessageMapper,
        )
    }

    @Test
    fun `loadEpisode success updates state with episode`() = runTest {
        val successSlot = slot<(Episode) -> Unit>()

        coEvery {
            getEpisodeDetailUseCase(
                params = 1,
                onSuccess = capture(successSlot),
                onFailure = any(),
            )
        } answers {
            successSlot.captured(testEpisode)
        }

        viewModel.processEvent(EpisodeDetailEvent.LoadEpisode(1))

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(testEpisode, viewModel.state.value.episode)
        assertTrue(viewModel.state.value.error == null)
    }

    @Test
    fun `loadEpisode failure updates state with error`() = runTest {
        val error = DomainError.NotFound
        val errorMessage = "Episode not found"
        val failureSlot = slot<(DomainError) -> Unit>()

        coEvery {
            getEpisodeDetailUseCase(
                params = 1,
                onSuccess = any(),
                onFailure = capture(failureSlot),
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(EpisodeDetailEvent.LoadEpisode(1))

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `onAppear without episode id exposes not found error`() = runTest {
        val emptyViewModel = EpisodeDetailViewModel(
            SavedStateHandle(),
            getEpisodeDetailUseCase,
            errorMessageMapper,
        )
        every { errorMessageMapper.map(DomainError.NotFound) } returns "Episode not found"

        emptyViewModel.onAppear()

        assertEquals("Episode not found", emptyViewModel.state.value.error)
        assertFalse(emptyViewModel.state.value.isLoading)
    }

    @Test
    fun `onAppear loads the episode when the id is present`() = runTest {
        val successSlot = slot<(Episode) -> Unit>()
        coEvery { getEpisodeDetailUseCase(1, capture(successSlot), any()) } answers {
            successSlot.captured(testEpisode)
        }

        viewModel.onAppear()

        assertEquals(testEpisode, viewModel.state.value.episode)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `navigateBack emits a navigate back effect`() = runTest {
        viewModel.processEvent(EpisodeDetailEvent.NavigateBack)

        val effect = viewModel.effect.first()
        assertTrue(effect is EpisodeDetailEffect.NavigateBack)
    }
}
