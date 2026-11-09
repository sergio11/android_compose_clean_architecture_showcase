package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of EpisodeRepository that orchestrates data sources
 * and translates technical exceptions to domain errors (ROP pattern).
 *
 * Offline-first strategy: memory -> local (fresh) -> remote -> local (stale) -> error.
 */
@Singleton
class EpisodeRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val memoryDataSource: MemoryDataSource,
    private val cachePolicy: CachePolicy,
    private val networkStatus: NetworkStatus
) : BaseRepository(), EpisodeRepository {

    companion object {
        private const val ALL_EPISODES_KEY = "all_episodes"
        private const val EPISODE_KEY_PREFIX = "episode_"
    }

    override suspend fun getAllEpisodes(): Result<List<Episode>, DomainError> {
        getFromMemory<List<Episode>>(ALL_EPISODES_KEY, memoryDataSource)
            ?.takeIf { it.isNotEmpty() }
            ?.let { return success(it) }

        val cachedData = (executeLocal { localDataSource.getAllEpisodes() } as? Result.Success)?.value

        if (cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated)) {
            cacheMemory(ALL_EPISODES_KEY, cachedData.data)
            return success(cachedData.data)
        }

        if (!networkStatus.isOnline()) {
            return cachedData?.let {
                cacheMemory(ALL_EPISODES_KEY, it.data)
                success(it.data)
            } ?: failure(DomainError.NoConnection)
        }

        return when (val remoteResult = executeRemote { remoteDataSource.getEpisodes() }) {
            is Result.Success -> {
                executeLocal { localDataSource.saveEpisodes(remoteResult.value) }
                cacheMemory(ALL_EPISODES_KEY, remoteResult.value)
                success(remoteResult.value)
            }
            is Result.Failure -> cachedData?.let {
                cacheMemory(ALL_EPISODES_KEY, it.data)
                success(it.data)
            } ?: remoteResult
        }
    }

    override suspend fun getEpisodeById(id: Int): Result<Episode, DomainError> {
        val memoryKey = "$EPISODE_KEY_PREFIX$id"
        getFromMemory<Episode>(memoryKey, memoryDataSource)?.let { return success(it) }

        val cachedData = (executeLocal { localDataSource.getEpisodeById(id) } as? Result.Success)?.value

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

        return when (val remoteResult = executeRemote { remoteDataSource.getEpisodeById(id) }) {
            is Result.Success -> {
                executeLocal { localDataSource.saveEpisodes(listOf(remoteResult.value)) }
                cacheMemory(memoryKey, remoteResult.value)
                success(remoteResult.value)
            }
            is Result.Failure -> cachedData?.let {
                cacheMemory(memoryKey, it.data)
                success(it.data)
            } ?: remoteResult
        }
    }

    override suspend fun syncEpisodes(): Result<Unit, DomainError> =
        executeRemote { remoteDataSource.getEpisodes() }
            .onSuccess { episodes ->
                executeLocal { localDataSource.saveEpisodes(episodes) }
                cacheMemory(ALL_EPISODES_KEY, episodes)
            }
            .map { }

    private suspend fun cacheMemory(key: String, value: Any) {
        executeMemoryPut { memoryDataSource.put(key, value) }
    }
}
