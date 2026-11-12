package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list

import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.GetEpisodesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode.SyncEpisodesUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.di.EpisodesErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Episode List screen.
 */
@HiltViewModel
class EpisodeListViewModel @Inject constructor(
    private val getEpisodesUseCase: GetEpisodesUseCase,
    private val syncEpisodesUseCase: SyncEpisodesUseCase,
    @EpisodesErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>,
) : MviViewModel<EpisodeListState, EpisodeListEvent, EpisodeListEffect>(
    EpisodeListState(),
) {

    override fun onAppear() {
        loadEpisodes()
    }

    override fun handleEvent(event: EpisodeListEvent) {
        when (event) {
            is EpisodeListEvent.LoadEpisodes -> loadEpisodes()

            is EpisodeListEvent.RefreshEpisodes -> refreshEpisodes()

            is EpisodeListEvent.NavigateToDetail ->
                sendEffect(EpisodeListEffect.NavigateToDetail(event.episodeId))
        }
    }

    private fun loadEpisodes(showLoading: Boolean = true) {
        viewModelScope.launch {
            updateState { copy(isLoading = showLoading, error = null) }

            getEpisodesUseCase(
                params = Unit,
                onSuccess = { episodes ->
                    updateState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            episodes = episodes,
                            error = null,
                        )
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isLoading = false, isRefreshing = false, error = errorMessage)
                    }
                    sendEffect(EpisodeListEffect.ShowError(errorMessage))
                },
            )
        }
    }

    private fun refreshEpisodes() {
        viewModelScope.launch {
            updateState { copy(isRefreshing = true, error = null) }

            syncEpisodesUseCase(
                params = Unit,
                onSuccess = { loadEpisodes(showLoading = false) },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState { copy(isRefreshing = false, error = errorMessage) }
                    sendEffect(EpisodeListEffect.ShowError(errorMessage))
                },
            )
        }
    }
}
