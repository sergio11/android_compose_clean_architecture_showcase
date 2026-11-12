package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.SyncCharactersUseCase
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
 * Handles loading, refreshing and favorite toggling.
 */
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val syncCharactersUseCase: SyncCharactersUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    @CharactersErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>,
) : MviViewModel<CharacterListState, CharacterListEvent, CharacterListEffect>(
    CharacterListState(),
) {

    override fun onAppear() {
        loadCharacters()
    }

    override fun handleEvent(event: CharacterListEvent) {
        when (event) {
            is CharacterListEvent.LoadCharacters -> loadCharacters()

            is CharacterListEvent.RefreshCharacters -> refreshCharacters()

            is CharacterListEvent.NavigateToDetail ->
                sendEffect(CharacterListEffect.NavigateToDetail(event.characterId))

            is CharacterListEvent.ToggleFavorite ->
                toggleFavorite(event.characterId, event.isFavorite)
        }
    }

    private fun loadCharacters(showLoading: Boolean = true) {
        viewModelScope.launch {
            updateState { copy(isLoading = showLoading, error = null) }

            getCharactersUseCase(
                params = Unit,
                onSuccess = { characters ->
                    updateState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            characters = characters,
                            error = null,
                        )
                    }
                    loadFavorites()
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isLoading = false, isRefreshing = false, error = errorMessage)
                    }
                    sendEffect(CharacterListEffect.ShowError(errorMessage))
                },
            )
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase(
                params = Unit,
                onSuccess = { favorites ->
                    updateState { copy(favoriteIds = favorites.map { it.id }.toSet()) }
                },
                onFailure = { /* Favorites are non critical for the list */ },
            )
        }
    }

    private fun refreshCharacters() {
        viewModelScope.launch {
            updateState { copy(isRefreshing = true, error = null) }

            syncCharactersUseCase(
                params = Unit,
                onSuccess = { loadCharacters(showLoading = false) },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState { copy(isRefreshing = false, error = errorMessage) }
                    sendEffect(CharacterListEffect.ShowError(errorMessage))
                },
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
                },
            )
        }
    }
}
