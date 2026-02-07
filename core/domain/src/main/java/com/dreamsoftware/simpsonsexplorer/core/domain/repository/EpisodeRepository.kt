package com.dreamsoftware.simpsonsexplorer.core.domain.repository

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode

/**
 * Repository for episode management with offline-first strategy
 */
interface EpisodeRepository {
    /**
     * Gets all episodes with offline-first support
     * Returns local data first, then attempts to update from remote
     */
    suspend fun getAllEpisodes(): Result<List<Episode>, DomainError>

    /**
     * Gets an episode by ID
     * Strategy: Memory -> Local -> Remote
     */
    suspend fun getEpisodeById(id: Int): Result<Episode, DomainError>

    /**
     * Forces synchronization with remote server
     */
    suspend fun syncEpisodes(): Result<Unit, DomainError>
}
