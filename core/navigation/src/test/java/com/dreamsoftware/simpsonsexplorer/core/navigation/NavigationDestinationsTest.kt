package com.dreamsoftware.simpsonsexplorer.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationDestinationsTest {

    @Test
    fun `character detail route builds the concrete path`() {
        assertEquals("characters/42", SimpsonDestination.characterDetail(42))
    }

    @Test
    fun `episode detail route builds the concrete path`() {
        assertEquals("episodes/7", SimpsonDestination.episodeDetail(7))
    }

    @Test
    fun `detail routes expose their arguments`() {
        assertEquals("characters/{characterId}", SimpsonDestination.CHARACTER_DETAIL_ROUTE)
        assertEquals("episodes/{episodeId}", SimpsonDestination.EPISODE_DETAIL_ROUTE)
    }

    @Test
    fun `top level routes contain every tab destination`() {
        assertTrue(
            SimpsonDestination.topLevelRoutes.containsAll(
                setOf(
                    SimpsonDestination.CHARACTER_LIST,
                    SimpsonDestination.SEARCH,
                    SimpsonDestination.EPISODES,
                    SimpsonDestination.FAVORITES,
                ),
            ),
        )
    }
}
