package com.dreamsoftware.simpsonsexplorer.core.data.datasource.local

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toDomain
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toEntity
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
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseLocalDataSource(dispatcher), LocalDataSource {

    override suspend fun getAllCharacters(): List<Character> = executeDatabaseCall {
        characterDao.getAllCharacters().map { it.toDomain() }
    }

    override suspend fun getCharacterById(id: Int): Character? = executeDatabaseCall {
        characterDao.getCharacterById(id)?.toDomain()
    }

    override suspend fun saveCharacters(characters: List<Character>) = executeDatabaseCall {
        characterDao.insertCharacters(characters.map { it.toEntity() })
    }

    override suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean) = executeDatabaseCall {
        characterDao.updateFavoriteStatus(id, isFavorite)
    }

    override suspend fun getFavoriteCharacters(): List<Character> = executeDatabaseCall {
        characterDao.getFavoriteCharacters().map { it.toDomain() }
    }

    override suspend fun getAllEpisodes(): List<Episode> = executeDatabaseCall {
        episodeDao.getAllEpisodes().map { it.toDomain() }
    }

    override suspend fun getEpisodeById(id: Int): Episode? = executeDatabaseCall {
        episodeDao.getEpisodeById(id)?.toDomain()
    }

    override suspend fun saveEpisodes(episodes: List<Episode>) = executeDatabaseCall {
        episodeDao.insertEpisodes(episodes.map { it.toEntity() })
    }
}
