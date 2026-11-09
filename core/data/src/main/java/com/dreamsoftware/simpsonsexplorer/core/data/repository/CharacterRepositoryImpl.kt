package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NetworkUnavailableException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NotFoundException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.ServerErrorException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.UnauthorizedException
import com.dreamsoftware.simpsonsexplorer.core.domain.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CharacterRepository that orchestrates data sources
 * and translates technical exceptions to domain errors (ROP pattern).
 *
 * Offline-first strategy: memory -> local (fresh) -> remote -> local (stale) -> error.
 */
@Singleton
class CharacterRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val memoryDataSource: MemoryDataSource,
    private val cachePolicy: CachePolicy,
    private val networkStatus: NetworkStatus
) : BaseRepository(), CharacterRepository {

    companion object {
        private const val ALL_CHARACTERS_KEY = "all_characters"
        private const val CHARACTER_KEY_PREFIX = "character_"
    }

    override suspend fun getAllCharacters(): Result<List<Character>, DomainError> {
        getFromMemory<List<Character>>(ALL_CHARACTERS_KEY, memoryDataSource)
            ?.takeIf { it.isNotEmpty() }
            ?.let { return success(it) }

        val cachedData = (executeLocal { localDataSource.getAllCharacters() } as? Result.Success)?.value

        if (cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated)) {
            cacheMemory(ALL_CHARACTERS_KEY, cachedData.data)
            return success(cachedData.data)
        }

        if (!networkStatus.isOnline()) {
            return cachedData?.let {
                cacheMemory(ALL_CHARACTERS_KEY, it.data)
                success(it.data)
            } ?: failure(DomainError.NoConnection)
        }

        return when (val remoteResult = executeRemote { remoteDataSource.getCharacters() }) {
            is Result.Success -> {
                executeLocal { localDataSource.saveCharacters(remoteResult.value) }
                cacheMemory(ALL_CHARACTERS_KEY, remoteResult.value)
                success(remoteResult.value)
            }
            is Result.Failure -> cachedData?.let {
                cacheMemory(ALL_CHARACTERS_KEY, it.data)
                success(it.data)
            } ?: remoteResult
        }
    }

    override suspend fun getCharacterById(id: Int): Result<Character, DomainError> {
        val memoryKey = "$CHARACTER_KEY_PREFIX$id"
        getFromMemory<Character>(memoryKey, memoryDataSource)?.let { return success(it) }

        val cachedData = (executeLocal { localDataSource.getCharacterById(id) } as? Result.Success)?.value

        if (cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated)) {
            cacheMemory(memoryKey, cachedData.data)
            return success(cachedData.data)
        }

        if (!networkStatus.isOnline()) {
            return cachedData?.let {
                cacheMemory(memoryKey, it.data)
                success(it.data)
            } ?: failure(DomainError.NoConnection)
        }

        return when (val remoteResult = executeRemote { remoteDataSource.getCharacterById(id) }) {
            is Result.Success -> {
                executeLocal { localDataSource.saveCharacters(listOf(remoteResult.value)) }
                cacheMemory(memoryKey, remoteResult.value)
                success(remoteResult.value)
            }
            is Result.Failure -> cachedData?.let {
                cacheMemory(memoryKey, it.data)
                success(it.data)
            } ?: remoteResult
        }
    }

    override suspend fun getFavoriteCharacters(): Result<List<Character>, DomainError> =
        executeLocal { localDataSource.getFavoriteCharacters() }

    override suspend fun updateFavoriteStatus(
        id: Int,
        isFavorite: Boolean
    ): Result<Unit, DomainError> =
        executeLocal { localDataSource.updateFavoriteStatus(id, isFavorite) }.map { }

    override suspend fun syncCharacters(): Result<Unit, DomainError> =
        executeRemote { remoteDataSource.getCharacters() }
            .onSuccess { characters ->
                executeLocal { localDataSource.saveCharacters(characters) }
                cacheMemory(ALL_CHARACTERS_KEY, characters)
            }
            .map { }

    private suspend fun cacheMemory(key: String, value: Any) {
        executeMemoryPut { memoryDataSource.put(key, value) }
    }
}
