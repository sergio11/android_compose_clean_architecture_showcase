package com.dreamsoftware.simpsonsexplorer.core.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.dreamsoftware.simpsonsexplorer.core.designsystem.theme.SimpsonsExplorerTheme
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail.CharacterDetailScreenContent
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail.CharacterDetailState
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites.FavoritesScreenContent
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites.FavoritesState
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search.SearchScreenContent
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search.SearchState
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail.EpisodeDetailScreenContent
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail.EpisodeDetailState
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list.EpisodeListScreenContent
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list.EpisodeListState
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
class ScreensScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val character = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        age = 39,
        imageUrl = "",
        phrases = listOf("D'oh!", "Mmm...")
    )

    private val episode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
        imageUrl = ""
    )

    @Test
    fun captureEpisodeList() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeListScreenContent(
                    state = EpisodeListState(episodes = listOf(episode), isRefreshing = true),
                    onRefresh = {},
                    onEpisodeClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/episode_list.png")
    }

    @Test
    fun captureEpisodeListError() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeListScreenContent(
                    state = EpisodeListState(error = "Something went wrong"),
                    onRefresh = {},
                    onEpisodeClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/episode_list_error.png")
    }

    @Test
    fun captureEpisodeListEmpty() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeListScreenContent(
                    state = EpisodeListState(),
                    onRefresh = {},
                    onEpisodeClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/episode_list_empty.png")
    }

    @Test
    fun captureCharacterDetail() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterDetailScreenContent(
                    state = CharacterDetailState(character = character, isFavorite = true),
                    onBackClick = {},
                    onToggleFavorite = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/character_detail.png")
    }

    @Test
    fun captureCharacterDetailError() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                CharacterDetailScreenContent(
                    state = CharacterDetailState(error = "Not found"),
                    onBackClick = {},
                    onToggleFavorite = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/character_detail_error.png")
    }

    @Test
    fun captureEpisodeDetail() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeDetailScreenContent(
                    state = EpisodeDetailState(episode = episode),
                    onBackClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/episode_detail.png")
    }

    @Test
    fun captureEpisodeDetailError() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeDetailScreenContent(
                    state = EpisodeDetailState(error = "Not found"),
                    onBackClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/episode_detail_error.png")
    }

    @Test
    fun captureFavorites() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                FavoritesScreenContent(
                    state = FavoritesState(favorites = listOf(character)),
                    onFavoriteClick = {},
                    onCharacterClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/favorites.png")
    }

    @Test
    fun captureFavoritesEmpty() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                FavoritesScreenContent(
                    state = FavoritesState(),
                    onFavoriteClick = {},
                    onCharacterClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/favorites_empty.png")
    }

    @Test
    fun captureSearchResults() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                SearchScreenContent(
                    state = SearchState(query = "homer", results = listOf(character)),
                    onQueryChange = {},
                    onClearQuery = {},
                    onCharacterClick = {},
                    onBackClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/search_results.png")
    }

    @Test
    fun captureSearchPrompt() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                SearchScreenContent(
                    state = SearchState(),
                    onQueryChange = {},
                    onClearQuery = {},
                    onCharacterClick = {},
                    onBackClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/search_prompt.png")
    }

    @Test
    fun captureSearchNoResults() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                SearchScreenContent(
                    state = SearchState(query = "nobody"),
                    onQueryChange = {},
                    onClearQuery = {},
                    onCharacterClick = {},
                    onBackClick = {},
                    snackbarHostState = SnackbarHostState()
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage("screenshots/search_no_results.png")
    }
}
