package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination

/**
 * Bottom navigation item model.
 */
data class BottomNavItem(
    val destination: SimpsonDestination,
    val titleResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * List of bottom navigation items.
 */
val bottomNavItems = listOf(
    BottomNavItem(
        destination = SimpsonDestination.CharacterList,
        titleResId = R.string.characters_title,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        destination = SimpsonDestination.Search,
        titleResId = R.string.search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    BottomNavItem(
        destination = SimpsonDestination.Episodes,
        titleResId = R.string.episodes_title,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    BottomNavItem(
        destination = SimpsonDestination.Favorites,
        titleResId = R.string.favorites_title,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    )
)



import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import com.dreamsoftware.simpsonsexplorer.core.ui.support.LocalSnackbarHostState

/**
 * Main navigation shell for the app.
 */
@Composable
fun MainNavigation() {
    val backstack = remember { 
        mutableStateListOf<SimpsonDestination>(SimpsonDestination.CharacterList) 
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val currentDestination = backstack.lastOrNull()

    val showBottomBar = bottomNavItems.any { it.destination == currentDestination }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentDestination == item.destination

                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.titleResId)
                                    )
                                },
                                label = { Text(stringResource(item.titleResId)) },
                                selected = isSelected,
                                onClick = {
                                    if (currentDestination != item.destination) {
                                        // Standard clear-and-push for root level navigation
                                        backstack.clear()
                                        backstack.add(item.destination)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            SimpsonsNavGraph(
                backstack = backstack,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
