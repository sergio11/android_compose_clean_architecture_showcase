package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Episode Detail screen.
 */
data class EpisodeDetailState(
    val isLoading: Boolean = false,
    val episode: Episode? = null,
    val error: String? = null,
) : UiState

/**
 * User events for Episode Detail screen.
 */
sealed class EpisodeDetailEvent : UiEvent {
    data class LoadEpisode(val episodeId: Int) : EpisodeDetailEvent()
    data object NavigateBack : EpisodeDetailEvent()
}

/**
 * One-time effects for Episode Detail screen.
 */
sealed class EpisodeDetailEffect : UiEffect {
    data object NavigateBack : EpisodeDetailEffect()
    data class ShowError(val message: String) : EpisodeDetailEffect()
}
