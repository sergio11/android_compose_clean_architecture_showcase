package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Radius
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.DisplayText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.EyebrowText

/**
 * Hero header for detail screens: framed portrait, eyebrow, comic title and a
 * horizontally scrollable chip row.
 */
@Composable
fun DetailHero(
    imageUrl: String,
    contentDescription: String,
    title: String,
    eyebrow: String,
    modifier: Modifier = Modifier,
    chips: @Composable () -> Unit = {},
) {
    CartoonCard(modifier = modifier.fillMaxWidth()) {
        val portraitShape = RoundedCornerShape(Radius.xl)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(190.dp)
                    .clip(portraitShape)
                    .border(3.dp, MaterialTheme.colorScheme.outline, portraitShape),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.ic_placeholder),
                error = painterResource(id = R.drawable.ic_placeholder),
            )
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        EyebrowText(text = eyebrow.uppercase(), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(Spacing.xs))
        DisplayText(
            text = title,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            chips()
        }
    }
}
