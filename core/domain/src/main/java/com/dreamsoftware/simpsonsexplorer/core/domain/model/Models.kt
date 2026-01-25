package com.dreamsoftware.simpsonsexplorer.core.domain.model

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val occupation: String,
    val gender: String,
    val origin: String,
    val imageUrl: String,
    val episodes: List<String> = emptyList()
)

data class Episode(
    val id: Int,
    val name: String,
    val description: String,
    val season: Int,
    val episodeNumber: Int,
    val airDate: String,
    val characters: List<String> = emptyList()
)
