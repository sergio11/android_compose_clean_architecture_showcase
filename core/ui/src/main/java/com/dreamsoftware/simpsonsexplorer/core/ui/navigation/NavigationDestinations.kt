package com.dreamsoftware.simpsonsexplorer.core.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Navigation destinations for the Simpsons Explorer app using Navigation 3.
 */
sealed interface SimpsonDestination {
    @Serializable
    data object CharacterList : SimpsonDestination

    @Serializable
    data class CharacterDetail(val characterId: Int) : SimpsonDestination

    @Serializable
    data object Search : SimpsonDestination

    @Serializable
    data object Episodes : SimpsonDestination

    @Serializable
    data object Favorites : SimpsonDestination
}
