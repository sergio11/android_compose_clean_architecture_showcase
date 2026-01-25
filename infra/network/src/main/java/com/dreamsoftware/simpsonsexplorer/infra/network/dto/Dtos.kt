package com.dreamsoftware.simpsonsexplorer.infra.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val occupation: String,
    val gender: String,
    val origin: String,
    val image: String,
    val firstEpisodeId: Int? = null,
    val episodes: List<String> = emptyList()
)

@Serializable
data class EpisodeDto(
    val id: Int,
    val name: String,
    val description: String,
    val season: Int,
    val episode: Int,
    val airDate: String,
    val characters: List<String> = emptyList()
)

@Serializable
data class ApiResponse<T>(
    val data: T,
    val status: String
)
