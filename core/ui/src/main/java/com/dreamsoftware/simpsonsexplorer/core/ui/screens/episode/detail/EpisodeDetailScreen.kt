package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Dimens
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch

@Composable
fun EpisodeDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: EpisodeDetailViewModel = hiltViewModel()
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
        }
    ) { state ->
        EpisodeDetailScreenContent(
            state = state,
            onBackClick = { viewModel.processEvent(EpisodeDetailEvent.NavigateBack) },
            onRetry = {
                state.episode?.id?.let {
                    viewModel.processEvent(EpisodeDetailEvent.LoadEpisode(it))
                }
            },
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
fun EpisodeDetailScreenContent(
    state: EpisodeDetailState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    AppScaffold(
        title = state.episode?.name ?: stringResource(R.string.episode_detail_title),
        navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
        onNavigationClick = onBackClick,
        snackbarHostState = snackbarHostState
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))
            state.error != null && state.episode == null -> ErrorScreen(
                message = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues)
            )
            state.episode == null -> EmptyScreen(
                message = stringResource(R.string.no_episodes_found),
                modifier = Modifier.padding(paddingValues)
            )
            else -> {
                val episode = requireNotNull(state.episode)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.padding_md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing_md)
                ) {
                    AsyncImage(
                        model = episode.imageUrl,
                        contentDescription = stringResource(R.string.episode_detail_title),
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .align(Alignment.CenterHorizontally),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.ic_placeholder),
                        error = painterResource(id = R.drawable.ic_placeholder)
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing_xs))
                    Text(
                        text = "S${episode.season}E${episode.episodeNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = episode.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    DetailSection(
                        title = stringResource(R.string.air_date),
                        content = episode.airDate.ifBlank { stringResource(R.string.unknown) }
                    )
                    if (episode.description.isNotBlank()) {
                        DetailSection(
                            title = stringResource(R.string.synopsis),
                            content = episode.description
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.card_corner_radius),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.card_elevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.padding_md)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(Dimens.spacing_xs))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
