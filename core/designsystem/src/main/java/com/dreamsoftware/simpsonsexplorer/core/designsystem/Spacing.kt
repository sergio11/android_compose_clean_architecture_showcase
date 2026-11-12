package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.ui.unit.dp

/**
 * Spacing scale used across the app. Values follow a 4dp base grid.
 */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

/**
 * Corner radii for the cartoon surfaces. The pill value is intentionally large
 * so chips always render as a capsule regardless of their height.
 */
object Radius {
    val xs = 8.dp
    val sm = 12.dp
    val md = 20.dp
    val lg = 28.dp
    val xl = 36.dp
    val pill = 999.dp
}

/**
 * Elevation values. Cartoon surfaces use the offset shadow in
 * [com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard]
 * instead of Material elevation, so these are reserved for menus and sheets.
 */
object Elevation {
    val none = 0.dp
    val sm = 2.dp
    val md = 4.dp
    val lg = 8.dp
}

/**
 * Motion durations in milliseconds.
 */
object Motion {
    const val SHORT = 150
    const val MEDIUM = 300
    const val LONG = 500
}
