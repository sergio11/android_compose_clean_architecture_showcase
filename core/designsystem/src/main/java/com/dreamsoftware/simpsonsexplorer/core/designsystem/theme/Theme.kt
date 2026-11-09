package com.dreamsoftware.simpsonsexplorer.core.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors

private val LightSimpsonsColorScheme = lightColorScheme(
    primary = SimpsonsColors.Primary,
    onPrimary = SimpsonsColors.OnPrimary,
    primaryContainer = SimpsonsColors.PrimaryContainer,
    onPrimaryContainer = SimpsonsColors.OnPrimaryContainer,
    secondary = SimpsonsColors.Secondary,
    onSecondary = SimpsonsColors.OnSecondary,
    secondaryContainer = SimpsonsColors.SecondaryContainer,
    onSecondaryContainer = SimpsonsColors.OnSecondaryContainer,
    tertiary = SimpsonsColors.Tertiary,
    onTertiary = SimpsonsColors.OnTertiary,
    tertiaryContainer = SimpsonsColors.TertiaryContainer,
    onTertiaryContainer = SimpsonsColors.OnTertiaryContainer,
    error = SimpsonsColors.Error,
    onError = SimpsonsColors.OnError,
    errorContainer = SimpsonsColors.ErrorContainer,
    onErrorContainer = SimpsonsColors.OnErrorContainer,
    background = SimpsonsColors.Background,
    onBackground = SimpsonsColors.OnBackground,
    surface = SimpsonsColors.Surface,
    onSurface = SimpsonsColors.OnSurface,
    surfaceVariant = SimpsonsColors.SurfaceVariant,
    onSurfaceVariant = SimpsonsColors.OnSurfaceVariant,
    outline = SimpsonsColors.Outline,
    outlineVariant = SimpsonsColors.OutlineVariant
)

private val DarkSimpsonsColorScheme = darkColorScheme(
    primary = SimpsonsColors.PrimaryDark,
    onPrimary = SimpsonsColors.OnPrimaryDark,
    primaryContainer = SimpsonsColors.PrimaryContainerDark,
    onPrimaryContainer = SimpsonsColors.OnPrimaryContainerDark,
    secondary = SimpsonsColors.SecondaryDark,
    onSecondary = SimpsonsColors.OnSecondaryDark,
    secondaryContainer = SimpsonsColors.SecondaryContainerDark,
    onSecondaryContainer = SimpsonsColors.OnSecondaryContainerDark,
    tertiary = SimpsonsColors.TertiaryDark,
    onTertiary = SimpsonsColors.OnTertiaryDark,
    tertiaryContainer = SimpsonsColors.TertiaryContainerDark,
    onTertiaryContainer = SimpsonsColors.OnTertiaryContainerDark,
    error = SimpsonsColors.ErrorDark,
    onError = SimpsonsColors.OnErrorDark,
    errorContainer = SimpsonsColors.ErrorContainerDark,
    onErrorContainer = SimpsonsColors.OnErrorContainerDark,
    background = SimpsonsColors.BackgroundDark,
    onBackground = SimpsonsColors.OnBackgroundDark,
    surface = SimpsonsColors.SurfaceDark,
    onSurface = SimpsonsColors.OnSurfaceDark,
    surfaceVariant = SimpsonsColors.SurfaceVariantDark,
    onSurfaceVariant = SimpsonsColors.OnSurfaceVariantDark,
    outline = SimpsonsColors.OutlineDark,
    outlineVariant = SimpsonsColors.OutlineVariantDark
)

private val SimpsonsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SimpsonsExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
                window.statusBarColor = colorScheme.primary.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        shapes = SimpsonsShapes,
        content = content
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
