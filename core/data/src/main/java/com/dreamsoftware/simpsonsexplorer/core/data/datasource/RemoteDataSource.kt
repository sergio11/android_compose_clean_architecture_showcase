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
 * @throws NetworkException on any network or HTTP error
 * @throws NotFoundException when resource is not found
 */
interface RemoteDataSource {

    /**
     * Fetches a page of characters from the remote API.
     *
     * @param page Optional page number for pagination
     * @return List of characters
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class)
    suspend fun getCharacters(page: Int? = null): List<Character>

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
     * Fetches a page of episodes from the remote API.
     *
     * @param page Optional page number for pagination
     * @return List of episodes
     * @throws NetworkException on any network or HTTP error
     */
    @Throws(NetworkException::class)
    suspend fun getEpisodes(page: Int? = null): List<Episode>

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
