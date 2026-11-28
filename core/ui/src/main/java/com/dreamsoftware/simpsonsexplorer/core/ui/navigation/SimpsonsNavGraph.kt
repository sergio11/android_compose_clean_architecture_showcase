package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail.CharacterDetailScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites.FavoritesScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list.CharacterListScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search.SearchScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail.EpisodeDetailScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list.EpisodeListScreen

/**
 * Navigation graph built on top of the stable Navigation Compose API.
 * The detail ViewModels receive their ids through SavedStateHandle.
 */
@Composable
fun SimpsonsNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = SimpsonDestination.CHARACTER_LIST,
        modifier = modifier,
    ) {
        composable(route = SimpsonDestination.CHARACTER_LIST) {
            CharacterListScreen(
                onNavigateToDetail = { characterId ->
                    navController.navigate(SimpsonDestination.characterDetail(characterId))
                },
                onNavigateToSearch = {
                    navController.navigate(SimpsonDestination.SEARCH) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }

        composable(
            route = SimpsonDestination.CHARACTER_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(SimpsonDestination.ARG_CHARACTER_ID) { type = NavType.IntType },
            ),
        ) {
            CharacterDetailScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(route = SimpsonDestination.SEARCH) {
            SearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { characterId ->
                    navController.navigate(SimpsonDestination.characterDetail(characterId))
                },
            )
        }

        composable(route = SimpsonDestination.EPISODES) {
            EpisodeListScreen(
                onNavigateToDetail = { episodeId ->
                    navController.navigate(SimpsonDestination.episodeDetail(episodeId))
                },
            )
        }

        composable(route = SimpsonDestination.FAVORITES) {
            FavoritesScreen(
                onNavigateToDetail = { characterId ->
                    navController.navigate(SimpsonDestination.characterDetail(characterId))
                },
            )
        }

        composable(
            route = SimpsonDestination.EPISODE_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(SimpsonDestination.ARG_EPISODE_ID) { type = NavType.IntType },
            ),
        ) {
            EpisodeDetailScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
