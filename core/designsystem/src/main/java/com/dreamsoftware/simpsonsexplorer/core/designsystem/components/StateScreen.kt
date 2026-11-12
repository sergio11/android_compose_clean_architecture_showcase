package com.dreamsoftware.simpsonsexplorer.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing

/**
 * Visual tone of a full-screen state.
 */
enum class StateKind {
    Loading,
    Error,
    Empty,
}

/**
 * Unified loading / error / empty state with an original illustration, a clear
 * message and at most one action.
 */
@Composable
fun StateScreen(
    kind: StateKind,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    illustration: (@Composable () -> Unit)? = null,
    actionContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (illustration != null) {
            illustration()
        } else {
            when (kind) {
                StateKind.Loading -> LoadingRing()
                StateKind.Error -> StarBurstIllustration()
                StateKind.Empty -> CloudIllustration()
            }
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        if (title != null) {
            AppText(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = if (kind == StateKind.Error) SimpsonsColors.tomato else MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
        }
        if (message != null) {
            AppText(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (onAction != null && actionLabel != null) {
            Spacer(modifier = Modifier.height(Spacing.lg))
            ComicButton(text = actionLabel, onClick = onAction)
        }
        actionContent?.let {
            Spacer(modifier = Modifier.height(Spacing.lg))
            it()
        }
    }
}

/**
 * Loading state with the product copy.
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    StateScreen(
        kind = StateKind.Loading,
        modifier = modifier,
        message = stringResource(R.string.loading),
    )
}
