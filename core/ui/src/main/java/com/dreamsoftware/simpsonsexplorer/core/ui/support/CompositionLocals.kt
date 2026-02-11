package com.dreamsoftware.simpsonsexplorer.core.ui.support

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.compositionLocalOf

/**
 * CompositionLocal to provide a [SnackbarHostState] throughout the app.
 */
val LocalSnackbarHostState = compositionLocalOf<SnackbarHostState> {
    error("No SnackbarHostState provided")
}
