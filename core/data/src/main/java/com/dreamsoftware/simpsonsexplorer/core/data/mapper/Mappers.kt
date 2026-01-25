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

fun CharacterDto.toEntity() = CharacterEntity(
    id = id,
    name = name,
    status = status,
    occupation = occupation,
    gender = gender,
    origin = origin,
    imageUrl = image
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

fun EpisodeDto.toDomain() = Episode(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episode,
    airDate = airDate,
    characters = characters
)

fun EpisodeDto.toEntity() = EpisodeEntity(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episode,
    airDate = airDate
)

fun EpisodeEntity.toDomain() = Episode(
    id = id,
    name = name,
    description = description,
    season = season,
    episodeNumber = episodeNumber,
    airDate = airDate
)
