package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites

import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.di.FavoritesErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Favorites screen.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    @FavoritesErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>
) : MviViewModel<FavoritesState, FavoritesEvent, FavoritesEffect>(
    FavoritesState()
) {

    override fun onAppear() {
        loadFavorites()
    }

    override fun handleEvent(event: FavoritesEvent) {
        when (event) {
            is FavoritesEvent.LoadFavorites -> loadFavorites()
            is FavoritesEvent.NavigateToDetail -> {
                sendEffect(FavoritesEffect.NavigateToDetail(event.characterId))
            }
            is FavoritesEvent.RemoveFavorite -> removeFavorite(event.characterId)
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            getCharactersUseCase(
                params = Unit,
                onSuccess = { characters ->
                    val favorites = characters.filter { /* TODO: Filter by favorite status */ false }
                    updateState {
                        copy(isLoading = false, favorites = favorites, error = null)
                    }
                },
                onFailure = { error ->
                    val errorMessage = errorMessageMapper.map(error)
                    updateState {
                        copy(isLoading = false, error = errorMessage)
                    }
                    sendEffect(FavoritesEffect.ShowError(errorMessage))
                }
            )
        }
    }

    private fun removeFavorite(characterId: Int) {
        viewModelScope.launch {
            val character = currentState.favorites.find { it.id == characterId }

            toggleFavoriteUseCase(
                params = ToggleFavoriteParams(characterId, false),
                onSuccess = {
                    updateState {
                        copy(favorites = favorites.filter { it.id != characterId })
                    }
                    character?.let {
                        sendEffect(FavoritesEffect.ShowRemoved(it.name))
                    }
                },
                onFailure = { error ->
                    sendEffect(FavoritesEffect.ShowError(errorMessageMapper.map(error)))
                }
            )
        }
    }
}
