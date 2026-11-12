package com.dreamsoftware.simpsonsexplorer.infra.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val UNKNOWN = "Unknown"

/**
 * Character payload returned by https://thesimpsonsapi.com/api/characters.
 */
@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String = UNKNOWN,
    val occupation: String = UNKNOWN,
    val gender: String = UNKNOWN,
    val age: Int? = null,
    @SerialName("portrait_path") val portraitPath: String = "",
    val description: String = "",
    val phrases: List<String> = emptyList(),
)

/**
 * Episode payload returned by https://thesimpsonsapi.com/api/episodes.
 */
@Serializable
data class EpisodeDto(
    val id: Int,
    val name: String,
    val synopsis: String = "",
    val season: Int,
    @SerialName("episode_number") val episodeNumber: Int,
    val airdate: String = "",
    @SerialName("image_path") val imagePath: String = "",
)

/**
 * Generic paginated envelope used by the API.
 */
@Serializable
data class PaginatedResponse<T>(
    val count: Int = 0,
    val pages: Int = 0,
    val results: List<T> = emptyList(),
)
