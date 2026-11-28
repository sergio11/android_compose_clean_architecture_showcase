package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.MetaChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.SeasonChip
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.DetailHero
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.InfoCard
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

@Composable
fun EpisodeDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: EpisodeDetailViewModel = hiltViewModel(),
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is EpisodeDetailEffect.NavigateBack -> onNavigateBack()

                is EpisodeDetailEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        },
    ) { state ->
        EpisodeDetailScreenContent(
            state = state,
            onBackClick = { viewModel.processEvent(EpisodeDetailEvent.NavigateBack) },
            onRetry = {
                state.episode?.id?.let {
                    viewModel.processEvent(EpisodeDetailEvent.LoadEpisode(it))
                }
            },
            snackbarHostState = snackbarHostState,
        )
    }
}

@Composable
fun EpisodeDetailScreenContent(
    state: EpisodeDetailState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    AppScaffold(
        title = state.episode?.name ?: stringResource(R.string.episode_detail_title),
        navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
        onNavigationClick = onBackClick,
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))

            state.error != null && state.episode == null -> ErrorScreen(
                message = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues),
            )

            state.episode == null -> EmptyScreen(
                title = stringResource(R.string.episodes_empty_title),
                message = stringResource(R.string.no_episodes_found),
                modifier = Modifier.padding(paddingValues),
            )

            else -> {
                val episode = requireNotNull(state.episode)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding())
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = Spacing.md,
                            end = Spacing.md,
                            top = Spacing.md,
                            bottom = paddingValues.calculateBottomPadding() + Spacing.md,
                        ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    DetailHero(
                        imageUrl = episode.imageUrl,
                        contentDescription = stringResource(R.string.cd_episode_image),
                        title = episode.name,
                        eyebrow = stringResource(R.string.episode_detail_eyebrow),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SeasonChip(
                            season = episode.season,
                            episodeNumber = episode.episodeNumber,
                        )
                        MetaChip(
                            label = stringResource(R.string.air_date),
                            value = episode.airDate.ifBlank { stringResource(R.string.unknown) },
                        )
                    }

                    if (episode.description.isNotBlank()) {
                        InfoCard(
                            label = stringResource(R.string.synopsis),
                            value = episode.description,
                        )
                    }
                }
            }
        }
    }
}
