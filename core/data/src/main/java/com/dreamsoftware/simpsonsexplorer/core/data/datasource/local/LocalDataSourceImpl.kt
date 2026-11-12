package com.dreamsoftware.simpsonsexplorer.core.data.datasource.local

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.CachedData
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toDomain
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toEntity
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.CharacterDao
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.EpisodeDao
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of LocalDataSource using BaseLocalDataSource for
 * centralized dispatcher management and exception handling.
 * Throws technical exceptions on database failures.
 */
@Singleton
class LocalDataSourceImpl @Inject constructor(
    private val characterDao: CharacterDao,
    private val episodeDao: EpisodeDao,
    @IoDispatcher dispatcher: CoroutineDispatcher,
) : BaseLocalDataSource(dispatcher),
    LocalDataSource {

    override suspend fun getAllCharacters(): CachedData<List<Character>>? = executeDatabaseCall {
        characterDao.getAllCharacters().takeIf { it.isNotEmpty() }?.let { characters ->
            CachedData(
                data = characters.map { it.toDomain() },
                lastUpdated = characters.maxOfOrNull { it.lastUpdated } ?: 0L,
            )
        }
    }

    override suspend fun getCharacterById(id: Int): CachedData<Character>? = executeDatabaseCall {
        characterDao.getCharacterById(id)?.let { character ->
            CachedData(
                data = character.toDomain(),
                lastUpdated = character.lastUpdated,
            )
        }
    }

    override suspend fun saveCharacters(characters: List<Character>) = executeDatabaseCall {
        val currentTime = System.currentTimeMillis()
        // REPLACE would reset the favorite flag, so keep the local favorites.
        val favoriteIds = characterDao.getFavoriteCharacters().map { it.id }.toSet()
        characterDao.insertCharacters(
            characters.map { character ->
                character.toEntity().copy(
                    isFavorite = character.id in favoriteIds,
                    lastUpdated = currentTime,
                )
            },
        )
    }

    override suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean) = executeDatabaseCall {
        characterDao.updateFavoriteStatus(id, isFavorite)
    }

    override suspend fun getFavoriteCharacters(): List<Character> = executeDatabaseCall {
        characterDao.getFavoriteCharacters().map { it.toDomain() }
    }

    override suspend fun getAllEpisodes(): CachedData<List<Episode>>? = executeDatabaseCall {
        episodeDao.getAllEpisodes().takeIf { it.isNotEmpty() }?.let { episodes ->
            CachedData(
                data = episodes.map { it.toDomain() },
                lastUpdated = episodes.maxOfOrNull { it.lastUpdated } ?: 0L,
            )
        }
    }

    override suspend fun getEpisodeById(id: Int): CachedData<Episode>? = executeDatabaseCall {
        episodeDao.getEpisodeById(id)?.let { episode ->
            CachedData(
                data = episode.toDomain(),
                lastUpdated = episode.lastUpdated,
            )
        }
    }

    override suspend fun saveEpisodes(episodes: List<Episode>) = executeDatabaseCall {
        val currentTime = System.currentTimeMillis()
        episodeDao.insertEpisodes(
            episodes.map { it.toEntity().copy(lastUpdated = currentTime) },
        )
    }
}
