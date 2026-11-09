package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState

/**
 * Bottom navigation item model.
 */
data class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(
        route = SimpsonDestination.CHARACTER_LIST,
        titleResId = R.string.characters_title,
        icon = Icons.Filled.Home
    ),
    BottomNavItem(
        route = SimpsonDestination.SEARCH,
        titleResId = R.string.search,
        icon = Icons.Filled.Search
    ),
    BottomNavItem(
        route = SimpsonDestination.EPISODES,
        titleResId = R.string.episodes_title,
        icon = Icons.Filled.DateRange
    ),
    BottomNavItem(
        route = SimpsonDestination.FAVORITES,
        titleResId = R.string.favorites_title,
        icon = Icons.Filled.Favorite
    )
)

/**
 * Main navigation shell for the app.
 */
@Composable
fun MainNavigation(
    navController: NavHostController = rememberNavController()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in SimpsonDestination.topLevelRoutes

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = stringResource(item.titleResId)
                                    )
                                },
                                label = { Text(stringResource(item.titleResId)) },
                                selected = isSelected,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                                ),
                                onClick = {
                                    if (!isSelected) {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            SimpsonsNavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
