package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Favorites screen.
 */
data class FavoritesState(
    val isLoading: Boolean = false,
    val favorites: List<Character> = emptyList(),
    val error: String? = null,
) : UiState

/**
 * User events for Favorites screen.
 */
sealed class FavoritesEvent : UiEvent {
    data object LoadFavorites : FavoritesEvent()
    data class NavigateToDetail(val characterId: Int) : FavoritesEvent()
    data class RemoveFavorite(val characterId: Int) : FavoritesEvent()
}

/**
 * One-time effects for Favorites screen.
 */
sealed class FavoritesEffect : UiEffect {
    data class NavigateToDetail(val characterId: Int) : FavoritesEffect()
    data class ShowError(val message: String) : FavoritesEffect()
    data class ShowRemoved(val characterName: String) : FavoritesEffect()
}
