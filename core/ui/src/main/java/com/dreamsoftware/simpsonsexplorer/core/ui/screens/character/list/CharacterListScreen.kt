package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Dimens
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.CharacterCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * Character List screen with ViewModel integration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    viewModel: CharacterListViewModel = hiltViewModel()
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
        }
    ) { state ->
        CharacterListScreenContent(
            state = state,
            onRefresh = { viewModel.processEvent(CharacterListEvent.RefreshCharacters) },
            onCharacterClick = { viewModel.processEvent(CharacterListEvent.NavigateToDetail(it)) },
            onFavoriteClick = { id, isFavorite ->
                viewModel.processEvent(CharacterListEvent.ToggleFavorite(id, isFavorite))
            },
            onSearchClick = onNavigateToSearch,
            snackbarHostState = snackbarHostState
        )
    }
}

/**
 * Character List screen content - renders UI based on state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreenContent(
    state: CharacterListState,
    onRefresh: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onFavoriteClick: (Int, Boolean) -> Unit,
    onSearchClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    AppScaffold(
        title = stringResource(R.string.characters_title),
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.retry)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSearchClick,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search)
                )
            }
        }
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))
            state.error != null && state.characters.isEmpty() -> ErrorScreen(
                message = state.error,
                onRetry = onRefresh,
                modifier = Modifier.padding(paddingValues)
            )
            state.characters.isEmpty() -> EmptyScreen(
                message = stringResource(R.string.no_characters_found),
                modifier = Modifier.padding(paddingValues)
            )
            else -> {
                Column {
                    if (state.isRefreshing) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(Dimens.padding_md),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing_sm)
                    ) {
                        items(items = state.characters, key = { it.id }) { character ->
                            CharacterCard(
                                character = character,
                                isFavorite = state.favoriteIds.contains(character.id),
                                onClick = { onCharacterClick(character.id) },
                                onFavoriteClick = {
                                    onFavoriteClick(
                                        character.id,
                                        state.favoriteIds.contains(character.id)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
