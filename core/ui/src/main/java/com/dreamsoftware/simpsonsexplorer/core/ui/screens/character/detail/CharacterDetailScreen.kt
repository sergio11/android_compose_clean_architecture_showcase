package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.EyebrowText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.MetaChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StatusChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StickerChip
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
fun CharacterDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel(),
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
        },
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
            snackbarHostState = snackbarHostState,
        )
    }
}

@Composable
fun CharacterDetailScreenContent(
    state: CharacterDetailState,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState,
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
                            SimpsonsColors.donut
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        },
    ) { paddingValues ->
        when {
            state.isLoading -> LoadingScreen(modifier = Modifier.padding(paddingValues))

            state.error != null && state.character == null -> ErrorScreen(
                message = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(paddingValues),
            )

            state.character == null -> EmptyScreen(
                title = stringResource(R.string.characters_empty_title),
                message = stringResource(R.string.character_not_found),
                modifier = Modifier.padding(paddingValues),
            )

            else -> {
                val character = requireNotNull(state.character)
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
                        imageUrl = character.imageUrl,
                        contentDescription = stringResource(R.string.cd_character_image),
                        title = character.name,
                        eyebrow = stringResource(R.string.character_detail_eyebrow),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatusChip(status = character.status)
                        MetaChip(
                            label = stringResource(R.string.gender),
                            value = character.gender,
                        )
                        character.age?.let { age ->
                            MetaChip(
                                label = stringResource(R.string.age),
                                value = age.toString(),
                            )
                        }
                    }

                    InfoCard(
                        label = stringResource(R.string.occupation),
                        value = character.occupation,
                    )

                    if (character.phrases.isNotEmpty()) {
                        CartoonCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            ) {
                                EyebrowText(text = stringResource(R.string.phrases).uppercase())
                                Spacer(modifier = Modifier.height(Spacing.xs))
                                character.phrases.forEach { phrase ->
                                    StickerChip(
                                        text = phrase,
                                        containerColor = SimpsonsColors.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
