package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import org.junit.Rule
import org.junit.Test

class CharacterListUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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
        ),
        Character(
            id = 2,
            name = "Marge Simpson",
            status = "Alive",
            occupation = "Homemaker",
            gender = "Female",
            origin = "Springfield",
            imageUrl = "",
            episodes = emptyList()
        )
    )

    @Test
    fun loadingState_showsLoading() {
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

        composeTestRule.onNodeWithText("Loading...").assertIsDisplayed()
    }

    @Test
    fun charactersList_showsCharacters() {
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

        composeTestRule.onNodeWithText("Homer Simpson").assertIsDisplayed()
        composeTestRule.onNodeWithText("Marge Simpson").assertIsDisplayed()
    }

    @Test
    fun errorState_showsError() {
        val errorMessage = "Failed to load"
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListContent(
                    state = CharacterListState(error = errorMessage),
                    onCharacterClick = {},
                    onRefresh = {},
                    onSearchClick = {},
                    onFavoriteToggle = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }
}
