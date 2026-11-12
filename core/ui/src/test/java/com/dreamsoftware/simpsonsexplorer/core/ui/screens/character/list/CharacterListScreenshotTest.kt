package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.material3.SnackbarHostState
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.ui.testing.ScreenshotTestBase
import com.dreamsoftware.simpsonsexplorer.core.ui.testing.capture
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Goldens for the character list, including dark mode and tablet layouts.
 */
class CharacterListScreenshotTest : ScreenshotTestBase() {

    private val characters = listOf(
        Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            imageUrl = "",
        ),
        Character(
            id = 2,
            name = "Marge Simpson",
            status = "Alive",
            occupation = "Homemaker",
            gender = "Female",
            imageUrl = "",
        ),
    )

    @Test
    fun captureSuccess() {
        showList(CharacterListState(characters = characters, favoriteIds = setOf(1)))
        composeTestRule.capture("character_list_success")
    }

    @Test
    fun captureLoading() {
        showList(CharacterListState(isLoading = true))
        composeTestRule.capture("character_list_loading")
    }

    @Test
    fun captureEmpty() {
        showList(CharacterListState())
        composeTestRule.capture("character_list_empty")
    }

    @Test
    fun captureError() {
        showList(CharacterListState(error = "Springfield is offline"))
        composeTestRule.capture("character_list_error")
    }

    @Test
    fun captureDarkSuccess() {
        showList(CharacterListState(characters = characters), darkTheme = true)
        composeTestRule.capture("character_list_dark")
    }

    @Test
    @Config(sdk = [33], qualifiers = "w900dp-h1100dp-xhdpi")
    fun captureTabletSuccess() {
        showList(CharacterListState(characters = characters))
        composeTestRule.capture("character_list_tablet")
    }

    private fun showList(state: CharacterListState, darkTheme: Boolean = false) {
        composeTestRule.setContent {
            SimpsonsExplorerTheme(darkTheme = darkTheme) {
                CharacterListScreenContent(
                    state = state,
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
    }
}
