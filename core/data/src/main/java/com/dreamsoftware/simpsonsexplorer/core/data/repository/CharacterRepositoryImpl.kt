package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CharacterRepository that orchestrates data sources
 * and translates technical exceptions to domain errors (ROP pattern).
 * Uses BaseRepository helpers for ROP operations with single exit point.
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

    override suspend fun getAllCharacters(): Result<List<Character>, DomainError> =
        getFromMemory<List<Character>>(ALL_CHARACTERS_KEY, memoryDataSource)
            ?.takeIf { it.isNotEmpty() }
            ?.let { success(it) }
            ?: run {
                val cachedData = (executeLocal { localDataSource.getAllCharacters() } as? Result.Success)?.value
                when {
                    cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated) -> {
                        executeMemoryPut { memoryDataSource.put(ALL_CHARACTERS_KEY, cachedData.data) }
                        success(cachedData.data)
                    }
                    networkStatus.isOnline() -> {
                        executeRemote { remoteDataSource.getCharacters() }.onSuccess { remote ->
                            executeLocal { localDataSource.saveCharacters(remote) }
                            executeMemoryPut { memoryDataSource.put(ALL_CHARACTERS_KEY, remote) }
                        }
                    }
                    cachedData != null -> {
                        executeMemoryPut { memoryDataSource.put(ALL_CHARACTERS_KEY, cachedData.data) }
                        success(cachedData.data)
                    }
                    else -> failure(DomainError.NoConnection)
                }
            }

    override suspend fun getCharacterById(id: Int): Result<Character, DomainError> {
        val memKey = "$CHARACTER_KEY_PREFIX$id"
        return getFromMemory<Character>(memKey, memoryDataSource)?.let { success(it) }
            ?: run {
                val cachedData = (executeLocal { localDataSource.getCharacterById(id) } as? Result.Success)?.value
                when {
                    cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated) -> {
                        executeMemoryPut { memoryDataSource.put(memKey, cachedData.data) }
                        success(cachedData.data)
                    }
                    networkStatus.isOnline() -> {
                        executeRemote { remoteDataSource.getCharacterById(id) }.onSuccess { remote ->
                            executeLocal { localDataSource.saveCharacters(listOf(remote)) }
                            executeMemoryPut { memoryDataSource.put(memKey, remote) }
                        }
                    }
                    cachedData != null -> {
                        executeMemoryPut { memoryDataSource.put(memKey, cachedData.data) }
                        success(cachedData.data)
                    }
                    else -> failure(DomainError.NoConnection)
                }
            }
    }

    override suspend fun getFavoriteCharacters(): Result<List<Character>, DomainError> {
        return executeLocal { localDataSource.getFavoriteCharacters() }
    }

    override suspend fun updateFavoriteStatus(
        id: Int,
        isFavorite: Boolean
    ): Result<Unit, DomainError> {
        return executeLocal { localDataSource.updateFavoriteStatus(id, isFavorite) }.map { }
    }

    override suspend fun syncCharacters(): Result<Unit, DomainError> {
        return executeRemote { remoteDataSource.getCharacters() }.onSuccess { characters ->
            executeLocal { localDataSource.saveCharacters(characters) }
            executeMemoryPut { memoryDataSource.put(ALL_CHARACTERS_KEY, characters) }
        }.map { }
    }
}
