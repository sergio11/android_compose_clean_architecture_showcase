package com.dreamsoftware.simpsonsexplorer.core.designsystem.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

/**
 * Reusable text component with configured style and overflow handling.
 */
@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    BasicText(
        text = text,
        style = style,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Headline text variant.
 */
@Composable
fun HeadlineText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    AppText(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Title text variant.
 */
@Composable
fun TitleText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    AppText(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Body text variant.
 */
@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    AppText(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Label text variant.
 */
@Composable
fun LabelText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    AppText(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}
