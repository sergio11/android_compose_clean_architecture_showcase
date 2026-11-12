package com.dreamsoftware.simpsonsexplorer.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dreamsoftware.simpsonsexplorer.core.designsystem.Spacing
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.AppText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.EyebrowText

/**
 * Labelled information block used by detail screens.
 */
@Composable
fun InfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    CartoonCard(modifier = modifier.fillMaxWidth()) {
        Column {
            EyebrowText(text = label.uppercase())
            Spacer(modifier = Modifier.height(Spacing.xs))
            AppText(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
