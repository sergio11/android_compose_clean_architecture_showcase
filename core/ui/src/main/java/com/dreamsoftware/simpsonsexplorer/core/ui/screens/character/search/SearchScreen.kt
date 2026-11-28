package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.CharacterCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SimpsonsSearchField
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * Search screen with ViewModel integration.
 */
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is SearchEffect.NavigateToDetail -> onNavigateToDetail(effect.characterId)

                is SearchEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        },
    ) { state ->
        SearchScreenContent(
            state = state,
            onQueryChange = { viewModel.processEvent(SearchEvent.UpdateQuery(it)) },
            onClearQuery = { viewModel.processEvent(SearchEvent.ClearQuery) },
            onCharacterClick = { viewModel.processEvent(SearchEvent.NavigateToDetail(it)) },
            onFavoriteClick = { id, isFavorite ->
                viewModel.processEvent(SearchEvent.ToggleFavorite(id, isFavorite))
            },
            onBackClick = onNavigateBack,
            snackbarHostState = snackbarHostState,
        )
    }
}

/**
 * Search screen content - renders UI based on state.
 */
@Composable
fun SearchScreenContent(
    state: SearchState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onFavoriteClick: (Int, Boolean) -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    AppScaffold(
        title = stringResource(R.string.search),
        eyebrow = stringResource(R.string.search_eyebrow),
        onNavigationClick = onBackClick,
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
        ) {
            SimpsonsSearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                onClear = onClearQuery,
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> LoadingScreen()

                    state.query.isNotEmpty() && state.results.isEmpty() -> EmptyScreen(
                        title = stringResource(R.string.no_results_title),
                        message = stringResource(R.string.no_results_found),
                    )

                    state.results.isNotEmpty() -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Spacing.md,
                            end = Spacing.md,
                            top = Spacing.md,
                            bottom = paddingValues.calculateBottomPadding() + Spacing.md,
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        items(items = state.results, key = { it.id }) { character ->
                            CharacterCard(
                                character = character,
                                isFavorite = state.favoriteIds.contains(character.id),
                                onClick = { onCharacterClick(character.id) },
                                onFavoriteClick = {
                                    onFavoriteClick(
                                        character.id,
                                        state.favoriteIds.contains(character.id),
                                    )
                                },
                            )
                        }
                    }

                    else -> EmptyScreen(
                        title = stringResource(R.string.search_empty_title),
                        message = stringResource(R.string.search_prompt),
                    )
                }
            }
        }
    }
}
