package com.dreamsoftware.simpsonsexplorer.core.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Radius
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors

private val LightSimpsonsColorScheme = lightColorScheme(
    primary = SimpsonsColors.primary,
    onPrimary = SimpsonsColors.onPrimary,
    primaryContainer = SimpsonsColors.primaryContainer,
    onPrimaryContainer = SimpsonsColors.onPrimaryContainer,
    inversePrimary = SimpsonsColors.inversePrimary,
    secondary = SimpsonsColors.secondary,
    onSecondary = SimpsonsColors.onSecondary,
    secondaryContainer = SimpsonsColors.secondaryContainer,
    onSecondaryContainer = SimpsonsColors.onSecondaryContainer,
    tertiary = SimpsonsColors.tertiary,
    onTertiary = SimpsonsColors.onTertiary,
    tertiaryContainer = SimpsonsColors.tertiaryContainer,
    onTertiaryContainer = SimpsonsColors.onTertiaryContainer,
    error = SimpsonsColors.error,
    onError = SimpsonsColors.onError,
    errorContainer = SimpsonsColors.errorContainer,
    onErrorContainer = SimpsonsColors.onErrorContainer,
    background = SimpsonsColors.background,
    onBackground = SimpsonsColors.onBackground,
    surface = SimpsonsColors.surface,
    onSurface = SimpsonsColors.onSurface,
    surfaceVariant = SimpsonsColors.surfaceVariant,
    onSurfaceVariant = SimpsonsColors.onSurfaceVariant,
    surfaceTint = SimpsonsColors.primary,
    surfaceDim = SimpsonsColors.surfaceDim,
    surfaceBright = SimpsonsColors.surfaceBright,
    surfaceContainerLowest = SimpsonsColors.surfaceContainerLowest,
    surfaceContainerLow = SimpsonsColors.surfaceContainerLow,
    surfaceContainer = SimpsonsColors.surfaceContainer,
    surfaceContainerHigh = SimpsonsColors.surfaceContainerHigh,
    surfaceContainerHighest = SimpsonsColors.surfaceContainerHighest,
    inverseSurface = SimpsonsColors.inverseSurface,
    inverseOnSurface = SimpsonsColors.inverseOnSurface,
    outline = SimpsonsColors.outlineStrong,
    outlineVariant = SimpsonsColors.outlineVariant,
    scrim = SimpsonsColors.scrim,
)

private val DarkSimpsonsColorScheme = darkColorScheme(
    primary = SimpsonsColors.primaryDark,
    onPrimary = SimpsonsColors.onPrimaryDark,
    primaryContainer = SimpsonsColors.primaryContainerDark,
    onPrimaryContainer = SimpsonsColors.onPrimaryContainerDark,
    inversePrimary = SimpsonsColors.inversePrimaryDark,
    secondary = SimpsonsColors.secondaryDark,
    onSecondary = SimpsonsColors.onSecondaryDark,
    secondaryContainer = SimpsonsColors.secondaryContainerDark,
    onSecondaryContainer = SimpsonsColors.onSecondaryContainerDark,
    tertiary = SimpsonsColors.tertiaryDark,
    onTertiary = SimpsonsColors.onTertiaryDark,
    tertiaryContainer = SimpsonsColors.tertiaryContainerDark,
    onTertiaryContainer = SimpsonsColors.onTertiaryContainerDark,
    error = SimpsonsColors.errorDark,
    onError = SimpsonsColors.onErrorDark,
    errorContainer = SimpsonsColors.errorContainerDark,
    onErrorContainer = SimpsonsColors.onErrorContainerDark,
    background = SimpsonsColors.backgroundDark,
    onBackground = SimpsonsColors.onBackgroundDark,
    surface = SimpsonsColors.surfaceDark,
    onSurface = SimpsonsColors.onSurfaceDark,
    surfaceVariant = SimpsonsColors.surfaceVariantDark,
    onSurfaceVariant = SimpsonsColors.onSurfaceVariantDark,
    surfaceTint = SimpsonsColors.primaryDark,
    surfaceDim = SimpsonsColors.surfaceDimDark,
    surfaceBright = SimpsonsColors.surfaceBrightDark,
    surfaceContainerLowest = SimpsonsColors.surfaceContainerLowestDark,
    surfaceContainerLow = SimpsonsColors.surfaceContainerLowDark,
    surfaceContainer = SimpsonsColors.surfaceContainerDark,
    surfaceContainerHigh = SimpsonsColors.surfaceContainerHighDark,
    surfaceContainerHighest = SimpsonsColors.surfaceContainerHighestDark,
    inverseSurface = SimpsonsColors.inverseSurfaceDark,
    inverseOnSurface = SimpsonsColors.inverseOnSurfaceDark,
    outline = SimpsonsColors.outlineStrongDark,
    outlineVariant = SimpsonsColors.outlineVariantDark,
    scrim = SimpsonsColors.scrimDark,
)

private val SimpsonsShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(Radius.xl),
)

/**
 * Applies the Springfield Cartoon Pop theme.
 *
 * Dynamic colour is disabled by default: the brand palette is part of the
 * product identity and must not be replaced by the wallpaper on Android 12+.
 */
@Composable
fun SimpsonsExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkSimpsonsColorScheme

        else -> LightSimpsonsColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            view.context.findActivity()?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SimpsonsTypography,
        shapes = SimpsonsShapes,
        content = content,
    )
}

/**
 * Walks the context chain until the host [Activity] is found.
 * Compose previews and some test hosts wrap the activity context.
 */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
