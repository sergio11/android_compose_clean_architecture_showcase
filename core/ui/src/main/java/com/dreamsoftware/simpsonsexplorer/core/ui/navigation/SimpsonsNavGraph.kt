package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.navigation3.NavDisplay
import androidx.navigation3.NavEntry
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail.CharacterDetailScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites.FavoritesScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list.CharacterListScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search.SearchScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.detail.EpisodeDetailScreen
import com.dreamsoftware.simpsonsexplorer.core.ui.screens.episode.list.EpisodeListScreen

/**
 * Main navigation graph for the app using Navigation 3 NavDisplay.
 */
@Composable
fun <T : Any> SimpsonsNavGraph(
    backstack: SnapshotStateList<T>,
    modifier: Modifier = Modifier
) {
    NavDisplay(
        backstack = backstack,
        modifier = modifier,
        onBack = { if (backstack.size > 1) backstack.removeAt(backstack.size - 1) },
        entryProvider = { key ->
            val destination = key as SimpsonDestination
            NavEntry(key) {
                when (destination) {
                    is SimpsonDestination.CharacterList -> {
                        CharacterListScreen(
                            onNavigateToDetail = { characterId ->
                                (backstack as SnapshotStateList<SimpsonDestination>).add(SimpsonDestination.CharacterDetail(characterId))
                            },
                            onNavigateToSearch = {
                                (backstack as SnapshotStateList<SimpsonDestination>).add(SimpsonDestination.Search)
                            }
                        )
                    }

                    is SimpsonDestination.CharacterDetail -> {
                        CharacterDetailScreen(
                            onNavigateBack = { 
                                if (backstack.size > 1) backstack.removeAt(backstack.size - 1) 
                            }
                        )
                    }

                    is SimpsonDestination.Search -> {
                        SearchScreen(
                            onNavigateBack = { 
                                if (backstack.size > 1) backstack.removeAt(backstack.size - 1) 
                            },
                            onNavigateToDetail = { characterId ->
                                (backstack as SnapshotStateList<SimpsonDestination>).add(SimpsonDestination.CharacterDetail(characterId))
                            }
                        )
                    }

                    is SimpsonDestination.Episodes -> {
                        EpisodeListScreen(
                            onNavigateToDetail = { /* TODO: Navigate to episode detail */ }
                        )
                    }

                    is SimpsonDestination.Favorites -> {
                        FavoritesScreen(
                            onNavigateToDetail = { characterId ->
                                (backstack as SnapshotStateList<SimpsonDestination>).add(SimpsonDestination.CharacterDetail(characterId))
                            }
                        )
                    }

                    is SimpsonDestination.EpisodeDetail -> {
                        EpisodeDetailScreen(
                            onNavigateBack = {
                                if (backstack.size > 1) backstack.removeAt(backstack.size - 1)
                            }
                        )
                    }
                }
            }
        }
    )
}
