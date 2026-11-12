package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.ui.graphics.Color

/**
 * Springfield Cartoon Pop palette.
 *
 * Brand hues live next to the Material 3 slots so screens can reach for either a
 * semantic role (`MaterialTheme.colorScheme.primary`) or an illustration accent
 * (`SimpsonsColors.donut`). Every slot is explicit: no colour is derived at
 * runtime, which keeps screenshots deterministic.
 */
object SimpsonsColors {
    // Brand accents (theme independent)
    val yellow = Color(0xFFFFD90F)
    val yellowDeep = Color(0xFFF5B700)
    val sky = Color(0xFF5AB0E8)
    val skyDeep = Color(0xFF1F7FC4)
    val donut = Color(0xFFF48FB1)
    val mint = Color(0xFF5FBF7F)
    val tomato = Color(0xFFE4572E)
    val ink = Color(0xFF2B1B12)
    val inkSoft = Color(0xFF6B5A4E)
    val cream = Color(0xFFFFF8E1)
    val paper = Color(0xFFFFFFFF)

    // Light scheme
    val primary = yellow
    val onPrimary = ink
    val primaryContainer = Color(0xFFFFE873)
    val onPrimaryContainer = ink
    val secondary = skyDeep
    val onSecondary = Color(0xFFFFFFFF)
    val secondaryContainer = sky
    val onSecondaryContainer = Color(0xFF06304A)
    val tertiary = donut
    val onTertiary = Color(0xFF4A0E22)
    val tertiaryContainer = Color(0xFFFFD3E0)
    val onTertiaryContainer = Color(0xFF5C1230)
    val error = Color(0xFFD64545)
    val onError = Color(0xFFFFFFFF)
    val errorContainer = Color(0xFFFFDAD6)
    val onErrorContainer = Color(0xFF5C0F0F)
    val background = cream
    val onBackground = ink
    val surface = paper
    val onSurface = ink
    val surfaceVariant = Color(0xFFFFF3C4)
    val onSurfaceVariant = inkSoft
    val outline = Color(0xFF8A7666)
    val outlineVariant = Color(0xFFE6D6B8)
    val outlineStrong = ink
    val surfaceDim = Color(0xFFF2E4C4)
    val surfaceBright = Color(0xFFFFFFFF)
    val surfaceContainerLowest = Color(0xFFFFFFFF)
    val surfaceContainerLow = Color(0xFFFFFCF0)
    val surfaceContainer = Color(0xFFFFFDF5)
    val surfaceContainerHigh = Color(0xFFFFF6DA)
    val surfaceContainerHighest = Color(0xFFFFEFC2)
    val inverseSurface = Color(0xFF3A2C22)
    val inverseOnSurface = Color(0xFFFFF4E2)
    val inversePrimary = yellow
    val scrim = Color(0xFF000000)
    val success = mint
    val warning = Color(0xFFF2A93B)

    // Dark scheme
    val primaryDark = yellow
    val onPrimaryDark = ink
    val primaryContainerDark = Color(0xFF6B5200)
    val onPrimaryContainerDark = Color(0xFFFFE873)
    val secondaryDark = Color(0xFF8CCDF5)
    val onSecondaryDark = Color(0xFF05263A)
    val secondaryContainerDark = Color(0xFF0E4A6E)
    val onSecondaryContainerDark = Color(0xFFC7E7FF)
    val tertiaryDark = Color(0xFFFFB3C9)
    val onTertiaryDark = Color(0xFF4A0E22)
    val tertiaryContainerDark = Color(0xFF6E2440)
    val onTertiaryContainerDark = Color(0xFFFFD3E0)
    val errorDark = Color(0xFFFFB4AB)
    val onErrorDark = Color(0xFF690005)
    val errorContainerDark = Color(0xFF93000A)
    val onErrorContainerDark = Color(0xFFFFDAD6)
    val backgroundDark = Color(0xFF14213D)
    val onBackgroundDark = Color(0xFFF3E9D2)
    val surfaceDark = Color(0xFF1E2A44)
    val onSurfaceDark = Color(0xFFF3E9D2)
    val surfaceVariantDark = Color(0xFF2B3A57)
    val onSurfaceVariantDark = Color(0xFFC9BBA4)
    val outlineDark = Color(0xFF9A8B76)
    val outlineVariantDark = Color(0xFF3A4A68)
    val outlineStrongDark = Color(0xFFF3E9D2)
    val surfaceDimDark = Color(0xFF101A30)
    val surfaceBrightDark = Color(0xFF3A4A68)
    val surfaceContainerLowestDark = Color(0xFF0D1628)
    val surfaceContainerLowDark = Color(0xFF18243C)
    val surfaceContainerDark = Color(0xFF1E2A44)
    val surfaceContainerHighDark = Color(0xFF26334F)
    val surfaceContainerHighestDark = Color(0xFF2E3D5C)
    val inverseSurfaceDark = Color(0xFFF3E9D2)
    val inverseOnSurfaceDark = Color(0xFF2B1B12)
    val inversePrimaryDark = Color(0xFF6B5200)
    val scrimDark = Color(0xFF000000)
    val successDark = Color(0xFF7BD389)
    val warningDark = Color(0xFFFFC46B)
}
