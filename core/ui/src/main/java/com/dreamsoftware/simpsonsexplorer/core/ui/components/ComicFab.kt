package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.BodyText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.LoadingRing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StickerChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.TitleText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.cartoonShadow

/**
 * Round floating action button with the cartoon outline.
 */
@Composable
fun ComicFab(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .cartoonShadow(28.dp, 4.dp, SimpsonsColors.ink)
            .border(2.dp, SimpsonsColors.ink, CircleShape),
        shape = CircleShape,
        containerColor = SimpsonsColors.yellow,
        contentColor = SimpsonsColors.ink,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

/**
 * Section header with an optional count pill.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    countText: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TitleText(text = title)
        if (countText != null) {
            StickerChip(
                text = countText,
                containerColor = SimpsonsColors.yellow,
                contentColor = SimpsonsColors.ink,
            )
        }
    }
}

/**
 * Inline refreshing indicator. Static by design so screenshots stay stable.
 */
@Composable
fun RefreshingBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LoadingRing(size = 18.dp)
        BodyText(
            text = stringResource(R.string.refreshing),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
