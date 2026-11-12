package com.dreamsoftware.simpsonsexplorer.infra.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val occupation: String,
    val gender: String,
    val age: Int? = null,
    val imageUrl: String = "",
    val phrases: String = "",
    val isFavorite: Boolean = false,
    val lastUpdated: Long = 0,
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val season: Int,
    val episodeNumber: Int,
    val airDate: String,
    val imageUrl: String = "",
    val lastUpdated: Long = 0,
)
