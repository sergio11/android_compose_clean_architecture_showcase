package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list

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
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EpisodeCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.RefreshingBar
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SectionHeader
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * Episode List screen with ViewModel integration.
 */
@Composable
fun EpisodeListScreen(
    onNavigateToDetail: (Int) -> Unit,
    viewModel: EpisodeListViewModel = hiltViewModel(),
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is EpisodeListEffect.NavigateToDetail -> onNavigateToDetail(effect.episodeId)

                is EpisodeListEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        },
    ) { state ->
        EpisodeListScreenContent(
            state = state,
            onRefresh = { viewModel.processEvent(EpisodeListEvent.RefreshEpisodes) },
            onEpisodeClick = { viewModel.processEvent(EpisodeListEvent.NavigateToDetail(it)) },
            snackbarHostState = snackbarHostState,
        )
    }
}

/**
 * Episode List screen content - renders UI based on state.
 */
@Composable
fun EpisodeListScreenContent(
    state: EpisodeListState,
    onRefresh: () -> Unit,
    onEpisodeClick: (Int) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    AppScaffold(
        title = stringResource(R.string.episodes_title),
        eyebrow = stringResource(R.string.episodes_eyebrow),
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.retry),
                )
            }
        },
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))

            state.error != null && state.episodes.isEmpty() -> ErrorScreen(
                message = state.error,
                onRetry = onRefresh,
                modifier = Modifier.padding(paddingValues),
            )

            state.episodes.isEmpty() -> EmptyScreen(
                title = stringResource(R.string.episodes_empty_title),
                message = stringResource(R.string.no_episodes_found),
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
                            title = stringResource(R.string.episodes_title),
                            countText = pluralStringResource(
                                R.plurals.episodes_count,
                                state.episodes.size,
                                state.episodes.size,
                            ),
                            modifier = Modifier.padding(bottom = Spacing.xs),
                        )
                    }
                    items(items = state.episodes, key = { it.id }) { episode ->
                        EpisodeCard(
                            episode = episode,
                            onClick = { onEpisodeClick(episode.id) },
                        )
                    }
                }
            }
        }
    }
}
