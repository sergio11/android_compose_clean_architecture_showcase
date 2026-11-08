package com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Dimens
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.ui.components.AppScaffold
import com.dreamsoftware.simpsonsexplorer.core.ui.components.EmptyScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.ErrorScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.components.LoadingScreen
import androidx.compose.runtime.rememberCoroutineScope
import com.dreamsoftware.simpsonsexplorer.core.ui.support.BaseScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHostState

@OptIn(ExperimentalMaterial3Api::class)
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
            onRetry = { state.episode?.id?.let { viewModel.processEvent(EpisodeDetailEvent.LoadEpisode(it)) } },
            snackbarHostState = snackbarHostState
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
                message = state.error ?: stringResource(R.string.error_unknown),
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues)
            )
            state.episode == null -> EmptyScreen(
                message = stringResource(R.string.character_not_found),
                modifier = Modifier.padding(paddingValues)
            )
            else -> {
                val episode = state.episode!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.padding_md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing_md)
                ) {
                    Text(
                        text = "S${episode.season}E${episode.episodeNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing_xs))
                    Text(
                        text = episode.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing_md))
                    DetailSection(title = stringResource(R.string.air_date), content = episode.airDate)
                    DetailSection(title = stringResource(R.string.characters), content = episode.characters.joinToString(", "))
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
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.card_elevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.padding_md)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(Dimens.spacing_xs))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
