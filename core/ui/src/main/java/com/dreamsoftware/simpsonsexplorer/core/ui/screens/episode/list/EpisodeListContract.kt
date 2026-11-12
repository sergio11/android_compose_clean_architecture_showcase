package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Episode List screen.
 */
data class EpisodeListState(
    val isLoading: Boolean = false,
    val episodes: List<Episode> = emptyList(),
    val error: String? = null,
    val isRefreshing: Boolean = false,
) : UiState

/**
 * User events for Episode List screen.
 */
sealed class EpisodeListEvent : UiEvent {
    data object LoadEpisodes : EpisodeListEvent()
    data object RefreshEpisodes : EpisodeListEvent()
    data class NavigateToDetail(val episodeId: Int) : EpisodeListEvent()
}

/**
 * One-time effects for Episode List screen.
 */
sealed class EpisodeListEffect : UiEffect {
    data class NavigateToDetail(val episodeId: Int) : EpisodeListEffect()
    data class ShowError(val message: String) : EpisodeListEffect()
}
