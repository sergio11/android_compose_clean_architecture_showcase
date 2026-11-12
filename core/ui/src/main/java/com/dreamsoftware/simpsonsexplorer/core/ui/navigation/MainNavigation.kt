package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SimpsonsBottomBar
import com.dreamsoftware.simpsonsexplorer.core.ui.components.SimpsonsBottomBarItem
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState

/**
 * Main navigation shell for the app.
 */
@Composable
fun MainNavigation(
    navController: NavHostController = rememberNavController(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in SimpsonDestination.topLevelRoutes

    val bottomNavItems = listOf(
        SimpsonsBottomBarItem(
            route = SimpsonDestination.CHARACTER_LIST,
            label = stringResource(R.string.characters_title),
            icon = Icons.Filled.Home,
        ),
        SimpsonsBottomBarItem(
            route = SimpsonDestination.SEARCH,
            label = stringResource(R.string.search),
            icon = Icons.Filled.Search,
        ),
        SimpsonsBottomBarItem(
            route = SimpsonDestination.EPISODES,
            label = stringResource(R.string.episodes_title),
            icon = Icons.Filled.DateRange,
        ),
        SimpsonsBottomBarItem(
            route = SimpsonDestination.FAVORITES,
            label = stringResource(R.string.favorites_title),
            icon = Icons.Filled.Favorite,
        ),
    )

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    SimpsonsBottomBar(
                        items = bottomNavItems,
                        currentRoute = currentRoute,
                        onItemClick = { item ->
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            SimpsonsNavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
