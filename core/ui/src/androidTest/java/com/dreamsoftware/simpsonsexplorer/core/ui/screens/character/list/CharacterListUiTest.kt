package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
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
    fun loadingState_showsLoading() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListScreenContent(
                    state = CharacterListState(isLoading = true),
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }

        composeTestRule.onNodeWithText("Loading...").assertIsDisplayed()
    }

    @Test
    fun charactersList_showsCharacters() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterListScreenContent(
                    state = CharacterListState(characters = testCharacters),
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState(),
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
                CharacterListScreenContent(
                    state = CharacterListState(error = errorMessage),
                    onRefresh = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onSearchClick = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }
}
