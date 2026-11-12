package com.dreamsoftware.simpsonsexplorer.core.data.mapper

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto

private const val IMAGE_BASE_URL = "https://cdn.thesimpsonsapi.com/500"
private const val PHRASES_DELIMITER = "\u001F"

private fun buildImageUrl(path: String): String = if (path.isBlank()) "" else "$IMAGE_BASE_URL$path"

fun CharacterDto.toDomain() = Character(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    age = age,
    imageUrl = buildImageUrl(portraitPath),
    phrases = phrases,
)

fun CharacterDto.toEntity(lastUpdated: Long = 0) = CharacterEntity(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    age = age,
    imageUrl = buildImageUrl(portraitPath),
    phrases = phrases.joinToString(PHRASES_DELIMITER),
    lastUpdated = lastUpdated,
)

fun CharacterEntity.toDomain() = Character(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    age = age,
    imageUrl = imageUrl,
    phrases = phrases
        .takeIf { it.isNotBlank() }
        ?.split(PHRASES_DELIMITER)
        ?: emptyList(),
)

fun Character.toEntity(lastUpdated: Long = 0) = CharacterEntity(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    age = age,
    imageUrl = imageUrl,
    phrases = phrases.joinToString(PHRASES_DELIMITER),
    lastUpdated = lastUpdated,
)

fun EpisodeDto.toDomain() = Episode(
    id = id,
    name = name,
    description = synopsis,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airdate,
    imageUrl = buildImageUrl(imagePath),
)

fun EpisodeDto.toEntity(lastUpdated: Long = 0) = EpisodeEntity(
    id = id,
    name = name,
    description = synopsis,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airdate,
    imageUrl = buildImageUrl(imagePath),
    lastUpdated = lastUpdated,
)

fun EpisodeEntity.toDomain() = Episode(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airDate,
    imageUrl = imageUrl,
)

fun Episode.toEntity(lastUpdated: Long = 0) = EpisodeEntity(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airDate,
    imageUrl = imageUrl,
    lastUpdated = lastUpdated,
)
