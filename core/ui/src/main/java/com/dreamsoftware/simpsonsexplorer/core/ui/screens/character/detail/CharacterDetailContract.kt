package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState

/**
 * Immutable UI State for Character Detail screen.
 */
data class CharacterDetailState(
    val isLoading: Boolean = false,
    val character: Character? = null,
    val isFavorite: Boolean = false,
    val error: String? = null,
) : UiState

/**
 * User events for Character Detail screen.
 */
sealed class CharacterDetailEvent : UiEvent {
    data class LoadCharacter(val characterId: Int) : CharacterDetailEvent()
    data object ToggleFavorite : CharacterDetailEvent()
    data object NavigateBack : CharacterDetailEvent()
}

/**
 * One-time effects for Character Detail screen.
 */
sealed class CharacterDetailEffect : UiEffect {
    data object NavigateBack : CharacterDetailEffect()
    data class ShowError(val message: String) : CharacterDetailEffect()
}
