package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Dimens
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.BodyText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.LabelText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.TitleText
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode

/**
 * Card component for displaying an episode in a list.
 */
@Composable
fun EpisodeCard(
    episode: Episode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Dimens.card_corner_radius),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.card_elevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.padding_md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = episode.imageUrl,
                contentDescription = stringResource(R.string.episode_detail_title),
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.ic_placeholder),
                error = painterResource(id = R.drawable.ic_placeholder)
            )
            Spacer(modifier = Modifier.width(Dimens.spacing_md))
            Column(modifier = Modifier.weight(1f)) {
                LabelText(
                    text = "S${episode.season}E${episode.episodeNumber}",
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(Dimens.spacing_xs))
                TitleText(
                    text = episode.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Dimens.spacing_xs))
                BodyText(
                    text = episode.airDate.ifBlank { episode.description },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
