package com.dreamsoftware.simpsonsexplorer.core.ui.testing

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Shared Roborazzi harness for the UI module.
 *
 * Robolectric runs with native graphics so the goldens are produced by the same
 * Skia renderer used on device. The SDK and qualifiers are pinned to keep the
 * bitmaps reproducible across machines.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
abstract class ScreenshotTestBase {

    @get:Rule
    val composeTestRule = createComposeRule()
}

/**
 * Captures the full composition into `src/test/screenshots/<name>.png`.
 */
fun ComposeContentTestRule.capture(name: String) {
    onRoot().captureRoboImage("src/test/screenshots/$name.png")
}
