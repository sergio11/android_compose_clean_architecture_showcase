package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Character List screen.
 */
data class CharacterListState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val error: String? = null,
    val isRefreshing: Boolean = false,
) : UiState

/**
 * User events for Character List screen.
 */
sealed class CharacterListEvent : UiEvent {
    data object LoadCharacters : CharacterListEvent()
    data object RefreshCharacters : CharacterListEvent()
    data class NavigateToDetail(val characterId: Int) : CharacterListEvent()
    data class ToggleFavorite(val characterId: Int, val isFavorite: Boolean) : CharacterListEvent()
}

/**
 * One-time effects for Character List screen.
 */
sealed class CharacterListEffect : UiEffect {
    data class NavigateToDetail(val characterId: Int) : CharacterListEffect()
    data class ShowError(val message: String) : CharacterListEffect()
}
