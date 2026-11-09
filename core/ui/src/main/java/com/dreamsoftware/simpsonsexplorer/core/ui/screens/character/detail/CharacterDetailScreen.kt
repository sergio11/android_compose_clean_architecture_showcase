package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
fun CharacterDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel()
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is CharacterDetailEffect.NavigateBack -> onNavigateBack()
                is CharacterDetailEffect.ShowError -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        }
    ) { state ->
        CharacterDetailScreenContent(
            state = state,
            onBackClick = { viewModel.processEvent(CharacterDetailEvent.NavigateBack) },
            onToggleFavorite = { viewModel.processEvent(CharacterDetailEvent.ToggleFavorite) },
            onRetry = {
                state.character?.id?.let {
                    viewModel.processEvent(CharacterDetailEvent.LoadCharacter(it))
                }
            },
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
fun CharacterDetailScreenContent(
    state: CharacterDetailState,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    AppScaffold(
        title = state.character?.name ?: stringResource(R.string.character_detail_title),
        navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
        onNavigationClick = onBackClick,
        snackbarHostState = snackbarHostState,
        actions = {
            if (state.character != null) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (state.isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (state.isFavorite) {
                            stringResource(R.string.remove_from_favorites)
                        } else {
                            stringResource(R.string.add_to_favorites)
                        },
                        tint = if (state.isFavorite) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))
            state.error != null && state.character == null -> ErrorScreen(
                message = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues)
            )
            state.character == null -> EmptyScreen(
                message = stringResource(R.string.character_not_found),
                modifier = Modifier.padding(paddingValues)
            )
            else -> {
                val character = requireNotNull(state.character)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.padding_md),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing_md)
                ) {
                    AsyncImage(
                        model = character.imageUrl,
                        contentDescription = stringResource(R.string.cd_character_image),
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .align(Alignment.CenterHorizontally),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(id = R.drawable.ic_placeholder),
                        error = painterResource(id = R.drawable.ic_placeholder)
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacing_sm))
                    DetailSection(title = stringResource(R.string.status), content = character.status)
                    DetailSection(
                        title = stringResource(R.string.occupation),
                        content = character.occupation
                    )
                    DetailSection(title = stringResource(R.string.gender), content = character.gender)
                    character.age?.let { age ->
                        DetailSection(
                            title = stringResource(R.string.age),
                            content = age.toString()
                        )
                    }
                    if (character.phrases.isNotEmpty()) {
                        DetailSection(
                            title = stringResource(R.string.phrases),
                            content = character.phrases.joinToString("\n• ", prefix = "• ")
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
