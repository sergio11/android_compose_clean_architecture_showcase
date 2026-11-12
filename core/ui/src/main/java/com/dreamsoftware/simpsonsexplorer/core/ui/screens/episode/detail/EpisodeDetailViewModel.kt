package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.GetEpisodeDetailUseCase
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.di.EpisodesErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Episode Detail screen.
 */
@HiltViewModel
class EpisodeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEpisodeDetailUseCase: GetEpisodeDetailUseCase,
    @EpisodesErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>,
) : MviViewModel<EpisodeDetailState, EpisodeDetailEvent, EpisodeDetailEffect>(
    EpisodeDetailState(),
) {

    private val episodeId: Int =
        savedStateHandle.get<Int>(SimpsonDestination.ARG_EPISODE_ID) ?: 0

    override fun onAppear() {
        if (episodeId > 0) {
            loadEpisode(episodeId)
        } else {
            updateState { copy(error = errorMessageMapper.map(DomainError.NotFound)) }
        }
    }

    override fun handleEvent(event: EpisodeDetailEvent) {
        when (event) {
            is EpisodeDetailEvent.LoadEpisode -> loadEpisode(event.episodeId)
            is EpisodeDetailEvent.NavigateBack -> sendEffect(EpisodeDetailEffect.NavigateBack)
        }
    }

    private fun loadEpisode(id: Int) {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            getEpisodeDetailUseCase(
                params = id,
                onSuccess = { episode ->
                    updateState {
                        copy(isLoading = false, episode = episode, error = null)
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState { copy(isLoading = false, error = errorMessage) }
                    sendEffect(EpisodeDetailEffect.ShowError(errorMessage))
                },
            )
        }
    }
}
