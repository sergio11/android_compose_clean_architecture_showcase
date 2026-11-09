package com.dreamsoftware.simpsonsexplorer.core.navigation

/**
 * Navigation routes for the Simpsons Explorer app.
 * Kept in a pure Kotlin module so every layer can reference them without UI dependencies.
 */
object SimpsonDestination {

    const val CHARACTER_LIST = "characters"
    const val SEARCH = "search"
    const val EPISODES = "episodes"
    const val FAVORITES = "favorites"

    const val ARG_CHARACTER_ID = "characterId"
    const val ARG_EPISODE_ID = "episodeId"

    const val CHARACTER_DETAIL_ROUTE = "characters/{$ARG_CHARACTER_ID}"
    const val EPISODE_DETAIL_ROUTE = "episodes/{$ARG_EPISODE_ID}"

    fun characterDetail(characterId: Int): String = "characters/$characterId"

    fun episodeDetail(episodeId: Int): String = "episodes/$episodeId"

    val topLevelRoutes: Set<String> = setOf(CHARACTER_LIST, SEARCH, EPISODES, FAVORITES)
}
