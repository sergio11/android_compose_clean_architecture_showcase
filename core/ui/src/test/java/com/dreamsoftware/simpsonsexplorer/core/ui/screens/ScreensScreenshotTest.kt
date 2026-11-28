package com.dreamsoftware.simpsonsexplorer.core.ui.screens

import androidx.compose.material3.SnackbarHostState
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
import com.dreamsoftware.simpsonsexplorer.core.ui.testing.ScreenshotTestBase
import com.dreamsoftware.simpsonsexplorer.core.ui.testing.capture
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Goldens for every screen state in the Springfield Cartoon Pop redesign.
 */
class ScreensScreenshotTest : ScreenshotTestBase() {

    private val character = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        age = 39,
        imageUrl = "",
        phrases = listOf("D'oh!", "Mmm..."),
    )

    private val episode = Episode(
        id = 1,
        name = "Simpsons Roasting on an Open Fire",
        description = "Homer discovers he won't be getting a Christmas bonus.",
        season = 1,
        episodeNumber = 1,
        airDate = "1989-12-17",
        imageUrl = "",
    )

    @Test
    fun captureEpisodeList() {
        showEpisodeList(EpisodeListState(episodes = listOf(episode), isRefreshing = true))
        composeTestRule.capture("episode_list")
    }

    @Test
    fun captureEpisodeListEmpty() {
        showEpisodeList(EpisodeListState())
        composeTestRule.capture("episode_list_empty")
    }

    @Test
    fun captureEpisodeListError() {
        showEpisodeList(EpisodeListState(error = "Something went wrong"))
        composeTestRule.capture("episode_list_error")
    }

    @Test
    @Config(sdk = [33], qualifiers = "w900dp-h1100dp-xhdpi")
    fun captureEpisodeListTablet() {
        showEpisodeList(EpisodeListState(episodes = listOf(episode)))
        composeTestRule.capture("episode_list_tablet")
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
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("character_detail")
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
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("character_detail_error")
    }

    @Test
    fun captureEpisodeDetail() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeDetailScreenContent(
                    state = EpisodeDetailState(episode = episode),
                    onBackClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("episode_detail")
    }

    @Test
    fun captureEpisodeDetailDark() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme(darkTheme = true) {
                EpisodeDetailScreenContent(
                    state = EpisodeDetailState(episode = episode),
                    onBackClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("episode_detail_dark")
    }

    @Test
    fun captureEpisodeDetailError() {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeDetailScreenContent(
                    state = EpisodeDetailState(error = "Not found"),
                    onBackClick = {},
                    onRetry = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("episode_detail_error")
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
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("favorites")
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
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
        composeTestRule.capture("favorites_empty")
    }

    @Test
    fun captureSearchResults() {
        showSearch(SearchState(query = "homer", results = listOf(character)))
        composeTestRule.capture("search_results")
    }

    @Test
    fun captureSearchPrompt() {
        showSearch(SearchState())
        composeTestRule.capture("search_prompt")
    }

    @Test
    fun captureSearchNoResults() {
        showSearch(SearchState(query = "nobody"))
        composeTestRule.capture("search_no_results")
    }

    private fun showEpisodeList(state: EpisodeListState) {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                EpisodeListScreenContent(
                    state = state,
                    onRefresh = {},
                    onEpisodeClick = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
    }

    private fun showSearch(state: SearchState) {
        composeTestRule.setContent {
            SimpsonsExplorerTheme {
                SearchScreenContent(
                    state = state,
                    onQueryChange = {},
                    onClearQuery = {},
                    onCharacterClick = {},
                    onFavoriteClick = { _, _ -> },
                    onBackClick = {},
                    snackbarHostState = SnackbarHostState(),
                )
            }
        }
    }
}
