package com.dreamsoftware.simpsonsexplorer

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun firstScreenIsCharacterList() {
        // Assert that "Characters" is selected in bottom nav
        composeTestRule.onNodeWithText("Characters").assertIsSelected()
    }

    @Test
    fun navigateToSearch() {
        composeTestRule.onNodeWithText("Search").performClick()
        composeTestRule.onNodeWithText("Search").assertIsSelected()
    }

    @Test
    fun navigateToEpisodes() {
        composeTestRule.onNodeWithText("Episodes").performClick()
        composeTestRule.onNodeWithText("Episodes").assertIsSelected()
    }

    @Test
    fun navigateToFavorites() {
        composeTestRule.onNodeWithText("Favorites").performClick()
        composeTestRule.onNodeWithText("Favorites").assertIsSelected()
    }
}
