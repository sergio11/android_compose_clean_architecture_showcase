package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Search screen.
 */
data class SearchState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Character> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val error: String? = null,
) : UiState

/**
 * User events for Search screen.
 */
sealed class SearchEvent : UiEvent {
    data class UpdateQuery(val query: String) : SearchEvent()
    data object ClearQuery : SearchEvent()
    data class NavigateToDetail(val characterId: Int) : SearchEvent()
    data class ToggleFavorite(val characterId: Int, val isFavorite: Boolean) : SearchEvent()
}

/**
 * One-time effects for Search screen.
 */
sealed class SearchEffect : UiEffect {
    data class NavigateToDetail(val characterId: Int) : SearchEffect()
    data class ShowError(val message: String) : SearchEffect()
}
