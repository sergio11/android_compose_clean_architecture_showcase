package com.dreamsoftware.simpsonsexplorer.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Radius
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing

/**
 * Draws the offset "sticker" shadow used by cartoon surfaces.
 */
fun Modifier.cartoonShadow(
    cornerRadius: Dp,
    offset: Dp,
    color: Color,
): Modifier = drawBehind {
    val radius = cornerRadius.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(offset.toPx(), offset.toPx()),
        size = size,
        cornerRadius = CornerRadius(radius, radius),
    )
}

/**
 * Surface with a thick ink border and an offset shadow, the core building block
 * of the Springfield Cartoon Pop language.
 */
@Composable
fun CartoonCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Radius.lg,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color = SimpsonsColors.ink,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Spacing.md),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .cartoonShadow(cornerRadius, shadowOffset, shadowColor)
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(contentPadding),
            content = content,
        )
    }
}
