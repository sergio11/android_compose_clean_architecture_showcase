package com.dreamsoftware.simpsonsexplorer.core.domain.model

/**
 * Character of The Simpsons universe.
 */
data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val occupation: String,
    val gender: String,
    val age: Int? = null,
    val imageUrl: String = "",
    val phrases: List<String> = emptyList(),
)

/**
 * Episode of The Simpsons universe.
 */
data class Episode(
    val id: Int,
    val name: String,
    val description: String,
    val season: Int,
    val episodeNumber: Int,
    val airDate: String,
    val imageUrl: String = "",
)
