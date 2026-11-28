package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.DonutIllustration
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.CharacterCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SectionHeader
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * Favorites screen with ViewModel integration.
 */
@Composable
fun FavoritesScreen(
    onNavigateToDetail: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()
    val removedMessage = stringResource(R.string.removed_from_favorites)

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is FavoritesEffect.NavigateToDetail -> onNavigateToDetail(effect.characterId)

                is FavoritesEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }

                is FavoritesEffect.ShowRemoved -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            "${effect.characterName}: $removedMessage",
                        )
                    }
                }
            }
        },
    ) { state ->
        FavoritesScreenContent(
            state = state,
            onFavoriteClick = { viewModel.processEvent(FavoritesEvent.RemoveFavorite(it)) },
            onCharacterClick = { onNavigateToDetail(it) },
            onRetry = { viewModel.processEvent(FavoritesEvent.LoadFavorites) },
            snackbarHostState = snackbarHostState,
        )
    }
}

/**
 * Favorites screen content - renders UI based on state.
 */
@Composable
fun FavoritesScreenContent(
    state: FavoritesState,
    onFavoriteClick: (Int) -> Unit,
    onCharacterClick: (Int) -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    AppScaffold(
        title = stringResource(R.string.favorites_title),
        eyebrow = stringResource(R.string.favorites_eyebrow),
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))

            state.error != null && state.favorites.isEmpty() -> ErrorScreen(
                message = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues),
            )

            state.favorites.isEmpty() -> EmptyScreen(
                title = stringResource(R.string.favorites_empty_title),
                message = stringResource(R.string.no_favorites),
                modifier = Modifier.padding(paddingValues),
                illustration = { DonutIllustration() },
            )

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 320.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentPadding = PaddingValues(
                        start = Spacing.md,
                        end = Spacing.md,
                        top = Spacing.md,
                        bottom = paddingValues.calculateBottomPadding() + Spacing.md,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(
                            title = stringResource(R.string.favorites_title),
                            countText = pluralStringResource(
                                R.plurals.characters_count,
                                state.favorites.size,
                                state.favorites.size,
                            ),
                            modifier = Modifier.padding(bottom = Spacing.xs),
                        )
                    }
                    items(items = state.favorites, key = { it.id }) { character ->
                        CharacterCard(
                            character = character,
                            isFavorite = true,
                            onClick = { onCharacterClick(character.id) },
                            onFavoriteClick = { onFavoriteClick(character.id) },
                        )
                    }
                }
            }
        }
    }
}
