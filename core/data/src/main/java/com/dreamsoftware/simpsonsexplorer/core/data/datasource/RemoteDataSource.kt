package com.dreamsoftware.simpsonsexplorer.core.data.datasource

import com.dreamsoftware.simpsonsexplorer.core.data.exception.NetworkException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NotFoundException
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode

/**
 * Remote DataSource for fetching data from the API.
 * Throws technical exceptions on failure.
 * 
 * All methods may throw:
 * @throws NetworkUnavailableException when there is no connectivity
 * @throws NotFoundException when resource is not found
 * @throws UnauthorizedException when authentication fails
 * @throws ServerErrorException when server returns 5xx
 * @throws NetworkTimeoutException when request times out
 */
interface RemoteDataSource {
    
    /**
     * Fetches characters from remote API.
     * 
     * @param page Optional page number for pagination
     * @param limit Optional limit of items per page
     * @return List of characters
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class)
    suspend fun getCharacters(page: Int? = null, limit: Int? = 20): List<Character>
    
    /**
     * Fetches a single character by ID.
     * 
     * @param id Character identifier
     * @return Character data
     * @throws NotFoundException when character doesn't exist
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class, NotFoundException::class)
    suspend fun getCharacterById(id: Int): Character
    
    /**
     * Fetches episodes from remote API.
     * 
     * @param page Optional page number for pagination
     * @param limit Optional limit of items per page
     * @return List of episodes
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class)
    suspend fun getEpisodes(page: Int? = null, limit: Int? = 20): List<Episode>
    
    /**
     * Fetches a single episode by ID.
     * 
     * @param id Episode identifier
     * @return Episode data
     * @throws NotFoundException when episode doesn't exist
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class, NotFoundException::class)
    suspend fun getEpisodeById(id: Int): Episode
}
