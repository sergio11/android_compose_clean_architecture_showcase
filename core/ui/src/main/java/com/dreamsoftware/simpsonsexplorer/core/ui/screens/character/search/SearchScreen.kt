package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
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
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import androidx.compose.runtime.rememberCoroutineScope
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHostState

/**
 * Search screen with ViewModel integration.
 */
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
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
        }
    ) { state ->
        SearchScreenContent(
            state = state,
            onQueryChange = { viewModel.processEvent(SearchEvent.UpdateQuery(it)) },
            onClearQuery = { viewModel.processEvent(SearchEvent.ClearQuery) },
            onCharacterClick = { viewModel.processEvent(SearchEvent.NavigateToDetail(it)) },
            onBackClick = onNavigateBack,
            snackbarHostState = snackbarHostState
        )
    }
}

/**
 * Search screen content - renders UI based on state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    state: SearchState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    AppScaffold(
        title = stringResource(R.string.search),
        navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
        onNavigationClick = onBackClick,
        snackbarHostState = snackbarHostState
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(
                query = state.query,
                onQueryChange = onQueryChange,
                onSearch = { },
                active = false,
                onActiveChange = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.padding_md, vertical = Dimens.spacing_sm),
                placeholder = { Text(stringResource(R.string.search_characters)) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = onClearQuery) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                        }
                    }
                }
            ) { }

            when {
                state.isLoading -> LoadingScreen()
                state.query.isNotEmpty() && state.results.isEmpty() && !state.isLoading -> EmptyScreen(
                    message = stringResource(R.string.no_results_found)
                )
                state.results.isNotEmpty() -> LazyColumn(
                    contentPadding = PaddingValues(Dimens.padding_md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing_sm)
                ) {
                    items(items = state.results, key = { it.id }) { character ->
                        CharacterCard(
                            character = character,
                            isFavorite = false,
                            onClick = { onCharacterClick(character.id) },
                            onFavoriteClick = { }
                        )
                    }
                }
                state.query.isEmpty() -> EmptyScreen(message = stringResource(R.string.search_prompt))
            }
        }
    }
}
