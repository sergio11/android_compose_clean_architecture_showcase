package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import androidx.lifecycle.viewModelScope
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.SearchCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteParams
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.di.SearchErrorMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Search screen.
 * Implements debounced search functionality.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCharactersUseCase: SearchCharactersUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    @SearchErrorMapper private val errorMessageMapper: IErrorMessageMapper<DomainError>,
) : MviViewModel<SearchState, SearchEvent, SearchEffect>(
    SearchState(),
) {

    private var searchJob: Job? = null

    override fun onAppear() {
        loadFavorites()
    }

    override fun handleEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.UpdateQuery -> updateQuery(event.query)

            is SearchEvent.ClearQuery -> clearQuery()

            is SearchEvent.NavigateToDetail -> {
                sendEffect(SearchEffect.NavigateToDetail(event.characterId))
            }

            is SearchEvent.ToggleFavorite -> {
                toggleFavorite(event.characterId, event.isFavorite)
            }
        }
    }

    private fun updateQuery(query: String) {
        updateState { copy(query = query) }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS) // Debounce
            if (query.isBlank()) {
                updateState { copy(results = emptyList(), error = null) }
            } else {
                performSearch(query)
            }
        }
    }

    private fun clearQuery() {
        searchJob?.cancel()
        updateState { copy(query = "", results = emptyList(), error = null) }
    }

    private suspend fun performSearch(query: String) {
        updateState { copy(isLoading = true, error = null) }

        searchCharactersUseCase(
            params = query,
            onSuccess = { results ->
                updateState {
                    copy(isLoading = false, results = results, error = null)
                }
            },
            onFailure = { error ->
                val errorMessage = errorMessageMapper.map(error)
                updateState {
                    copy(isLoading = false, error = errorMessage)
                }
                sendEffect(SearchEffect.ShowError(errorMessage))
            },
        )
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase(
                params = Unit,
                onSuccess = { favorites ->
                    updateState { copy(favoriteIds = favorites.map { it.id }.toSet()) }
                },
                onFailure = { },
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
                    sendEffect(SearchEffect.ShowError(errorMessageMapper.map(error)))
                },
            )
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
