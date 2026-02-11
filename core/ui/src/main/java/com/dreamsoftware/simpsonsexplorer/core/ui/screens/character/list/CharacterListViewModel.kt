package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteParams
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.di.CharactersErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Character List screen.
 * Handles loading, refreshing, and favorite toggling.
 */
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    @CharactersErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>
) : MviViewModel<CharacterListState, CharacterListEvent, CharacterListEffect>(
    CharacterListState()
) {

    override fun onAppear() {
        loadCharacters()
    }

    override fun handleEvent(event: CharacterListEvent) {
        when (event) {
            is CharacterListEvent.LoadCharacters -> loadCharacters()
            is CharacterListEvent.RefreshCharacters -> refreshCharacters()
            is CharacterListEvent.NavigateToDetail -> {
                sendEffect(CharacterListEffect.NavigateToDetail(event.characterId))
            }
            is CharacterListEvent.ToggleFavorite -> toggleFavorite(event.characterId, event.isFavorite)
        }
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            getCharactersUseCase(
                params = Unit,
                onSuccess = { characters ->
                    val favoriteIds = characters.filter { /* TODO: Check favorites */ false }.map { it.id }.toSet()
                    updateState {
                        copy(
                            isLoading = false,
                            characters = characters,
                            favoriteIds = favoriteIds,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isLoading = false, error = errorMessage)
                    }
                    sendEffect(CharacterListEffect.ShowError(errorMessage))
                }
            )
        }
    }

    private fun refreshCharacters() {
        viewModelScope.launch {
            updateState { copy(isRefreshing = true, error = null) }

            getCharactersUseCase(
                params = Unit,
                onSuccess = { characters ->
                    updateState {
                        copy(isRefreshing = false, characters = characters, error = null)
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isRefreshing = false, error = errorMessage)
                    }
                }
            )
        }
    }

    private fun toggleFavorite(characterId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            toggleFavoriteUseCase(
                params = ToggleFavoriteParams(characterId, !isFavorite),
                onSuccess = {
                    updateState {
                        val newFavorites = if (isFavorite) {
                            favoriteIds - characterId
                        } else {
                            favoriteIds + characterId
                        }
                        copy(favoriteIds = newFavorites)
                    }
                },
                onFailure = { error ->
                    sendEffect(CharacterListEffect.ShowError(errorMessageMapper.map(error)))
                }
            )
        }
    }
}
