package com.dreamsoftware.simpsonsexplorer.core.data.mapper

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto

fun CharacterDto.toDomain() = Character(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    origin = origin,
    imageUrl = image,
    episodes = episodes
)

fun CharacterDto.toEntity(lastUpdated: Long = 0) = CharacterEntity(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    origin = origin,
    imageUrl = image,
    lastUpdated = lastUpdated
)

fun CharacterEntity.toDomain() = Character(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    origin = origin,
    imageUrl = imageUrl
)

fun Character.toEntity(lastUpdated: Long = 0) = CharacterEntity(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    origin = origin,
    imageUrl = imageUrl,
    lastUpdated = lastUpdated
)

fun EpisodeDto.toDomain() = Episode(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episode,
    airDate = airDate,
    characters = characters
)

fun EpisodeDto.toEntity(lastUpdated: Long = 0) = EpisodeEntity(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episode,
    airDate = airDate,
    lastUpdated = lastUpdated
)

fun EpisodeEntity.toDomain() = Episode(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airDate
)

fun Episode.toEntity(lastUpdated: Long = 0) = EpisodeEntity(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airDate,
    lastUpdated = lastUpdated
)
