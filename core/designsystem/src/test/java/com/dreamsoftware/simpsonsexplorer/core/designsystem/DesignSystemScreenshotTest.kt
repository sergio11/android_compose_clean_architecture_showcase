package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.dp
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.AppText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.BodyText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.CartoonCard
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.ComicButton
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.DisplayText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.DonutIllustration
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.EyebrowText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.HeadlineText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.LabelText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.MetaChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.SeasonChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StateKind
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StateScreen
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.StatusChip
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.TitleText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import org.junit.Test

/**
 * Golden coverage for the Springfield Cartoon Pop design system.
 */
class DesignSystemScreenshotTest : ScreenshotTestBase() {

    @Test
    fun captureTypographyAndComponents() {
        composeTestRule.showcase(darkTheme = false)
        composeTestRule.capture("design_system_light")
    }

    @Test
    fun captureDarkComponents() {
        composeTestRule.showcase(darkTheme = true)
        composeTestRule.capture("design_system_dark")
    }

    @Test
    fun captureEmptyState() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                StateScreen(
                    kind = StateKind.Empty,
                    modifier = Modifier.background(MaterialTheme.colorScheme.background),
                    title = "Nobody in town",
                    message = "Try another search",
                    actionLabel = "Retry",
                    onAction = {},
                )
            }
        }
        composeTestRule.capture("design_system_empty_state")
    }
}

private fun ComposeContentTestRule.showcase(darkTheme: Boolean) {
    setContent {
        SimpsonsExplorerTheme(darkTheme = darkTheme) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                EyebrowText(text = "SPRINGFIELD RESIDENTS")
                DisplayText(text = "Cartoon Pop")
                HeadlineText(text = "Headline")
                TitleText(text = "Title")
                BodyText(text = "Body copy in Nunito")
                LabelText(text = "LABEL")
                AppText(text = "App text")
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatusChip(status = "Alive")
                    SeasonChip(season = 1, episodeNumber = 2)
                    MetaChip(label = "AGE", value = "39")
                }
                CartoonCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        DonutIllustration(size = 72.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            TitleText(text = "Homer Simpson")
                            BodyText(text = "Safety Inspector")
                        }
                    }
                }
                ComicButton(text = "Watch now", onClick = {})
            }
        }
    }
}
