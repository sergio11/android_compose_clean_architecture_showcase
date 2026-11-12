package com.dreamsoftware.simpsonsexplorer.core.ui.support

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.MviViewModel
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEffect
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiEvent
import com.dreamsoftware.simpsonsexplorer.core.ui.mvi.UiState
import kotlinx.coroutines.flow.collectLatest

/**
 * Base Screen Composable that handles State collection and Effect observation.
 */
@Composable
fun <S : UiState, E : UiEvent, F : UiEffect> BaseScreen(
    viewModel: MviViewModel<S, E, F>,
    onEffect: (F) -> Unit,
    content: @Composable (S) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onAppear()
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            onEffect(effect)
        }
    }

    content(state)
}
