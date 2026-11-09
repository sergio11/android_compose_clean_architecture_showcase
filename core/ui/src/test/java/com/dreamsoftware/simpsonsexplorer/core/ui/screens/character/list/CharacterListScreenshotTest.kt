package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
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
class CharacterListScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testCharacters = listOf(
        Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            imageUrl = ""
        )
    )

    @Test
    fun captureCharacterListSuccess() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListScreenContent(
                    state = CharacterListState(characters = testCharacters),
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/character_list_success.png")
    }

    @Test
    fun captureCharacterListLoading() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListScreenContent(
                    state = CharacterListState(isLoading = true),
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/character_list_loading.png")
    }
}
