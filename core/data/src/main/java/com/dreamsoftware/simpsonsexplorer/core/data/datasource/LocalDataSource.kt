package com.dreamsoftware.simpsonsexplorer.core.data.datasource

import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseException
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import kotlin.jvm.Throws

/**
 * Wrapper for cached data with its associated timestamp.
 */
data class CachedData<T>(
    val data: T,
    val lastUpdated: Long
)

/**
 * Local DataSource for persistence with Room.
 * Throws technical exceptions on database failures.
 * 
 * All methods may throw:
 * @throws DatabaseException when database operation fails
 * @throws DatabaseConstraintException when constraint is violated
 */
interface LocalDataSource {
    
    @Throws(DatabaseException::class)
    suspend fun getAllCharacters(): CachedData<List<Character>>?
    
    @Throws(DatabaseException::class)
    suspend fun getCharacterById(id: Int): CachedData<Character>?
    
    @Throws(DatabaseException::class)
    suspend fun saveCharacters(characters: List<Character>)
    
    @Throws(DatabaseException::class)
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)
    
    @Throws(DatabaseException::class)
    suspend fun getFavoriteCharacters(): List<Character>
    
    @Throws(DatabaseException::class)
    suspend fun getAllEpisodes(): CachedData<List<Episode>>?
    
    @Throws(DatabaseException::class)
    suspend fun getEpisodeById(id: Int): CachedData<Episode>?
    
    @Throws(DatabaseException::class)
    suspend fun saveEpisodes(episodes: List<Episode>)
}
