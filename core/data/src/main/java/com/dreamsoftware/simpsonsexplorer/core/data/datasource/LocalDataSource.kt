package com.dreamsoftware.simpsonsexplorer.core.data.datasource

import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseException
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import kotlin.jvm.Throws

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
    suspend fun getAllCharacters(): List<Character>
    
    @Throws(DatabaseException::class)
    suspend fun getCharacterById(id: Int): Character?
    
    @Throws(DatabaseException::class)
    suspend fun saveCharacters(characters: List<Character>)
    
    @Throws(DatabaseException::class)
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)
    
    @Throws(DatabaseException::class)
    suspend fun getFavoriteCharacters(): List<Character>
    
    @Throws(DatabaseException::class)
    suspend fun getAllEpisodes(): List<Episode>
    
    @Throws(DatabaseException::class)
    suspend fun getEpisodeById(id: Int): Episode?
    
    @Throws(DatabaseException::class)
    suspend fun saveEpisodes(episodes: List<Episode>)
}
