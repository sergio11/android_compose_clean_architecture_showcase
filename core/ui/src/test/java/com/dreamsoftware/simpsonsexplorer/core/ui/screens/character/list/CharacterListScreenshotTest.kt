package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.github.takahirom.roborazzi.RoborazziRule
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

    @get:Rule
    val roborazziRule = RoborazziRule(
        composeProvider = { composeTestRule },
        captureRoot = composeTestRule.onRoot(),
        options = RoborazziRule.Options(
            outputDirectoryPath = "screenshots"
        )
    )

    private val testCharacters = listOf(
        Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            origin = "Springfield",
            imageUrl = "",
            episodes = emptyList()
        )
    )

    @Test
    fun captureCharacterListSuccess() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListContent(
                    state = CharacterListState(characters = testCharacters),
                    onCharacterClick = {},
                    onRefresh = {},
                    onSearchClick = {},
                    onFavoriteToggle = { _, _ -> }
                )
            }
        }
        
        composeTestRule.onRoot().captureRoboImage("screenshots/character_list_success.png")
    }

    @Test
    fun captureCharacterListLoading() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListContent(
                    state = CharacterListState(isLoading = true),
                    onCharacterClick = {},
                    onRefresh = {},
                    onSearchClick = {},
                    onFavoriteToggle = { _, _ -> }
                )
            }
        }
        
        composeTestRule.onRoot().captureRoboImage("screenshots/character_list_loading.png")
    }
}
