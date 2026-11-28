package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.CharacterCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ComicFab
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.RefreshingBar
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SectionHeader
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * Character List screen with ViewModel integration.
 */
@Composable
fun CharacterListScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    viewModel: CharacterListViewModel = hiltViewModel(),
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is CharacterListEffect.NavigateToDetail -> onNavigateToDetail(effect.characterId)

                is CharacterListEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        },
    ) { state ->
        CharacterListScreenContent(
            state = state,
            onRefresh = { viewModel.processEvent(CharacterListEvent.RefreshCharacters) },
            onCharacterClick = { viewModel.processEvent(CharacterListEvent.NavigateToDetail(it)) },
            onFavoriteClick = { id, isFavorite ->
                viewModel.processEvent(CharacterListEvent.ToggleFavorite(id, isFavorite))
            },
            onSearchClick = onNavigateToSearch,
            snackbarHostState = snackbarHostState,
        )
    }
}

/**
 * Character List screen content - renders UI based on state.
 */
@Composable
fun CharacterListScreenContent(
    state: CharacterListState,
    onRefresh: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onFavoriteClick: (Int, Boolean) -> Unit,
    onSearchClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    AppScaffold(
        title = stringResource(R.string.characters_title),
        eyebrow = stringResource(R.string.characters_eyebrow),
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.retry),
                )
            }
        },
        floatingActionButton = {
            ComicFab(
                onClick = onSearchClick,
                icon = Icons.Default.Search,
                contentDescription = stringResource(R.string.search),
            )
        },
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))

            state.error != null && state.characters.isEmpty() -> ErrorScreen(
                message = state.error,
                onRetry = onRefresh,
                modifier = Modifier.padding(paddingValues),
            )

            state.characters.isEmpty() -> EmptyScreen(
                title = stringResource(R.string.characters_empty_title),
                message = stringResource(R.string.no_characters_found),
                modifier = Modifier.padding(paddingValues),
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
            ) {
                if (state.isRefreshing) {
                    RefreshingBar(modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs))
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 320.dp),
                    modifier = Modifier.fillMaxSize(),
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
                            title = stringResource(R.string.springfield),
                            countText = pluralStringResource(
                                R.plurals.characters_count,
                                state.characters.size,
                                state.characters.size,
                            ),
                            modifier = Modifier.padding(bottom = Spacing.xs),
                        )
                    }
                    items(items = state.characters, key = { it.id }) { character ->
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
            }
        }
    }
}
