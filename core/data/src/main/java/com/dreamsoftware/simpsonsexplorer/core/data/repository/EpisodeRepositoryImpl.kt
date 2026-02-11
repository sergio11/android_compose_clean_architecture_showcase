package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of EpisodeRepository that orchestrates data sources
 * and translates technical exceptions to domain errors (ROP pattern).
 * Uses BaseRepository helpers for ROP operations with single exit point.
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

    override suspend fun getAllEpisodes(): Result<List<Episode>, DomainError> =
        getFromMemory<List<Episode>>(ALL_EPISODES_KEY, memoryDataSource)
            ?.takeIf { it.isNotEmpty() }
            ?.let { success(it) }
            ?: run {
                val cachedData = (executeLocal { localDataSource.getAllEpisodes() } as? Result.Success)?.value
                when {
                    cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated) -> {
                        executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, cachedData.data) }
                        success(cachedData.data)
                    }
                    networkStatus.isOnline() -> {
                        executeRemote { remoteDataSource.getEpisodes() }.onSuccess { remote ->
                            executeLocal { localDataSource.saveEpisodes(remote) }
                            executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, remote) }
                        }
                    }
                    cachedData != null -> {
                        executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, cachedData.data) }
                        success(cachedData.data)
                    }
                    else -> failure(DomainError.NoConnection)
                }
            }

    override suspend fun getEpisodeById(id: Int): Result<Episode, DomainError> {
        val memKey = "$EPISODE_KEY_PREFIX$id"
        return getFromMemory<Episode>(memKey, memoryDataSource)?.let { success(it) }
            ?: run {
                val cachedData = (executeLocal { localDataSource.getEpisodeById(id) } as? Result.Success)?.value
                when {
                    cachedData != null && cachePolicy.isCacheValid(cachedData.lastUpdated) -> {
                        executeMemoryPut { memoryDataSource.put(memKey, cachedData.data) }
                        success(cachedData.data)
                    }
                    networkStatus.isOnline() -> {
                        executeRemote { remoteDataSource.getEpisodeById(id) }.onSuccess { remote ->
                            executeLocal { localDataSource.saveEpisodes(listOf(remote)) }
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

    override suspend fun syncEpisodes(): Result<Unit, DomainError> {
        return executeRemote { remoteDataSource.getEpisodes() }.onSuccess { eps ->
            executeLocal { localDataSource.saveEpisodes(eps) }
            executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, eps) }
        }.map { }
    }
}
