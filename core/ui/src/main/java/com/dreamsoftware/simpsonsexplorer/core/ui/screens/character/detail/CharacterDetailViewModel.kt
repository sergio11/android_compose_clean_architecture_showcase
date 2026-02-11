package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharacterDetailUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.di.CharacterDetailErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Character Detail screen.
 */
@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    @CharacterDetailErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>
) : MviViewModel<CharacterDetailState, CharacterDetailEvent, CharacterDetailEffect>(
    CharacterDetailState()
) {

    private val characterId: Int = savedStateHandle.get<Int>("characterId") ?: 0

    override fun onAppear() {
        if (characterId > 0) {
            loadCharacter(characterId)
        }
    }

    override fun handleEvent(event: CharacterDetailEvent) {
        when (event) {
            is CharacterDetailEvent.LoadCharacter -> loadCharacter(event.characterId)
            is CharacterDetailEvent.ToggleFavorite -> toggleFavorite()
            is CharacterDetailEvent.NavigateBack -> sendEffect(CharacterDetailEffect.NavigateBack)
        }
    }

    private fun loadCharacter(id: Int) {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            getCharacterDetailUseCase(
                params = id,
                onSuccess = { character ->
                    updateState {
                        copy(isLoading = false, character = character, error = null)
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isLoading = false, error = errorMessage)
                    }
                    sendEffect(CharacterDetailEffect.ShowError(errorMessage))
                }
            )
        }
    }

    private fun toggleFavorite() {
        val character = currentState.character ?: return

        viewModelScope.launch {
            toggleFavoriteUseCase(
                params = ToggleFavoriteParams(character.id, !currentState.isFavorite),
                onSuccess = {
                    updateState { copy(isFavorite = !isFavorite) }
                },
                onFailure = { error ->
                    sendEffect(CharacterDetailEffect.ShowError(errorMessageMapper.map(error)))
                }
            )
        }
    }
}
