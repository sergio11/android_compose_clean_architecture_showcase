package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Radius
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.BodyText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StatusChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.TitleText
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character

/**
 * Character row card: portrait, name, occupation, status pill and a floating
 * favourite toggle.
 */
@Composable
fun CharacterCard(
    character: Character,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CartoonCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val portraitShape = RoundedCornerShape(Radius.md)
            AsyncImage(
                model = character.imageUrl,
                contentDescription = stringResource(R.string.cd_character_image),
                modifier = Modifier
                    .size(84.dp)
                    .clip(portraitShape)
                    .border(2.dp, MaterialTheme.colorScheme.outline, portraitShape),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.ic_placeholder),
                error = painterResource(id = R.drawable.ic_placeholder),
            )
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.xs),
            ) {
                TitleText(
                    text = character.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BodyText(
                    text = character.occupation,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusChip(status = character.status)
            }
            Spacer(modifier = Modifier.width(Spacing.sm))
            FavoriteToggle(isFavorite = isFavorite, onClick = onFavoriteClick)
        }
    }
}

@Composable
private fun FavoriteToggle(
    isFavorite: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.1f else 1f,
        label = "favorite-scale",
    )
    Box(
        modifier = Modifier
            .scale(scale)
            .size(44.dp)
            .clip(CircleShape)
            .background(if (isFavorite) SimpsonsColors.donut else MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) {
                stringResource(R.string.remove_from_favorites)
            } else {
                stringResource(R.string.add_to_favorites)
            },
            tint = if (isFavorite) SimpsonsColors.ink else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
