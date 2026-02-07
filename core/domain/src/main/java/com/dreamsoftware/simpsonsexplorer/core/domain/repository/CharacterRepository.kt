package com.dreamsoftware.simpsonsexplorer.core.domain.repository

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character

/**
 * Repository for character management with offline-first strategy
 */
interface CharacterRepository {
    /**
     * Gets all characters with offline-first support
     * Returns local data first, then attempts to update from remote
     */
    suspend fun getAllCharacters(): Result<List<Character>, DomainError>

    /**
     * Gets a character by ID
     * Strategy: Memory -> Local -> Remote
     */
    suspend fun getCharacterById(id: Int): Result<Character, DomainError>

    /**
     * Gets favorite characters (local only)
     */
    suspend fun getFavoriteCharacters(): Result<List<Character>, DomainError>

    /**
     * Updates the favorite status of a character
     */
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean): Result<Unit, DomainError>

    /**
     * Forces synchronization with remote server
     */
    suspend fun syncCharacters(): Result<Unit, DomainError>
}
