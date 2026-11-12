package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StateKind
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StateScreen
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.LoadingScreen as DesignLoadingScreen

/**
 * Full screen loading indicator.
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    DesignLoadingScreen(modifier = modifier)
}

/**
 * Error state with retry action.
 */
@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StateScreen(
        kind = StateKind.Error,
        modifier = modifier,
        title = stringResource(R.string.error_title),
        message = message,
        actionLabel = stringResource(R.string.retry),
        onAction = onRetry,
    )
}

/**
 * Empty state with an optional custom action slot.
 */
@Composable
fun EmptyScreen(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    illustration: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    StateScreen(
        kind = StateKind.Empty,
        modifier = modifier,
        title = title,
        message = message,
        illustration = illustration,
        actionContent = action,
    )
}
