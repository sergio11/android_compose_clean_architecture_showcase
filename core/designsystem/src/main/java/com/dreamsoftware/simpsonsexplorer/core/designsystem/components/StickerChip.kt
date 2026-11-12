package com.dreamsoftware.simpsonsexplorer.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Radius
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing

/**
 * Pill-shaped label with the same border and offset shadow as [CartoonCard].
 */
@Composable
fun StickerChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    leadingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(Radius.pill)
    Row(
        modifier = modifier
            .cartoonShadow(Radius.pill, 2.dp, SimpsonsColors.ink)
            .clip(shape)
            .background(containerColor)
            .border(2.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

/**
 * Status pill: colour plus text, never colour alone.
 */
@Composable
fun StatusChip(
    status: String,
    modifier: Modifier = Modifier,
) {
    val normalized = status.lowercase()
    val (container, content) = when (normalized) {
        "alive" -> SimpsonsColors.mint to SimpsonsColors.ink
        "deceased", "dead" -> SimpsonsColors.tomato to Color.White
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = when (normalized) {
        "alive" -> stringResource(R.string.status_alive)
        "deceased", "dead" -> stringResource(R.string.status_dead)
        else -> stringResource(R.string.status_unknown)
    }
    StickerChip(
        text = label,
        modifier = modifier,
        containerColor = container,
        contentColor = content,
    )
}

/**
 * Season/episode pill, localised through a formatted string resource.
 */
@Composable
fun SeasonChip(
    season: Int,
    episodeNumber: Int,
    modifier: Modifier = Modifier,
) {
    StickerChip(
        text = stringResource(R.string.season_episode, season, episodeNumber),
        modifier = modifier,
        containerColor = SimpsonsColors.sky,
        contentColor = Color(0xFF06304A),
    )
}

/**
 * Compact label/value pair used for metadata rows.
 */
@Composable
fun MetaChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(Radius.pill))
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
