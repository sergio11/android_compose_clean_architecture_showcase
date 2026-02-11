package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Dimens
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.ui.components.CharacterCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import androidx.compose.runtime.rememberCoroutineScope
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHostState

/**
 * Favorites screen with ViewModel integration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onNavigateToDetail: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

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
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        }
    ) { state ->
        FavoritesScreenContent(
            state = state,
            onFavoriteClick = { viewModel.processEvent(FavoritesEvent.RemoveFavorite(it)) },
            onCharacterClick = { onNavigateToDetail(it) },
            onRetry = { viewModel.processEvent(FavoritesEvent.LoadFavorites) },
            snackbarHostState = snackbarHostState
        )
    }
}

/**
 * Favorites screen content - renders UI based on state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreenContent(
    state: FavoritesState,
    onFavoriteClick: (Int) -> Unit,
    onCharacterClick: (Int) -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    AppScaffold(
        title = stringResource(R.string.favorites_title),
        snackbarHostState = snackbarHostState
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))
            state.error != null && state.favorites.isEmpty() -> ErrorScreen(
                message = state.error ?: stringResource(R.string.error_unknown),
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues)
            )
            state.favorites.isEmpty() -> EmptyScreen(
                message = stringResource(R.string.no_favorites),
                modifier = Modifier.padding(paddingValues)
            )
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(Dimens.padding_md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing_sm)
                ) {
                    items(items = state.favorites, key = { it.id }) { character ->
                        CharacterCard(
                            character = character,
                            isFavorite = true,
                            onClick = { onCharacterClick(character.id) },
                            onFavoriteClick = { onFavoriteClick(character.id) }
                        )
                    }
                }
            }
        }
    }
}
