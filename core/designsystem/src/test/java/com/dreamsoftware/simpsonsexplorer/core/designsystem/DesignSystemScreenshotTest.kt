package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.AppText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.BodyText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.HeadlineText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.LabelText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.components.TitleText
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class DesignSystemScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureTypographyAndTheme() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                Column {
                    AppText(text = "App text")
                    HeadlineText(text = "Headline")
                    TitleText(text = "Title")
                    BodyText(text = "Body")
                    LabelText(text = "Label")
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/design_system.png")
    }

    @Test
    fun captureDarkTheme() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme(darkTheme = true) {
                BodyText(text = "Dark body")
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/design_system_dark.png")
    }
}
