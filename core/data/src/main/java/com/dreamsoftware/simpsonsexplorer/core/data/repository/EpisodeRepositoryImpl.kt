package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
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
    private val memoryDataSource: MemoryDataSource
) : BaseRepository(), EpisodeRepository {

    companion object {
        private const val ALL_EPISODES_KEY = "all_episodes"
        private const val EPISODE_KEY_PREFIX = "episode_"
    }

    override suspend fun getAllEpisodes(): Result<List<Episode>, DomainError> {
        val result = getFromMemory<List<Episode>>(ALL_EPISODES_KEY, memoryDataSource)
            ?.takeIf { it.isNotEmpty() }
            ?.let { success(it) }
            ?: executeLocal { localDataSource.getAllEpisodes() }.onSuccess { local ->
                executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, local) }
            }

        if (result is Result.Success && result.value.isNotEmpty()) {
            return result
        }

        return executeRemote { remoteDataSource.getEpisodes() }.onSuccess { remote ->
            executeLocal { localDataSource.saveEpisodes(remote) }
            executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, remote) }
        }
    }

    override suspend fun getEpisodeById(id: Int): Result<Episode, DomainError> {
        val memKey = "$EPISODE_KEY_PREFIX$id"

        val memoryResult = getFromMemory<Episode>(memKey, memoryDataSource)?.let { success(it) }
        if (memoryResult != null) return memoryResult

        val localResult = executeLocal { localDataSource.getEpisodeById(id) }.onSuccess { ep ->
            executeMemoryPut { memoryDataSource.put(memKey, ep) }
        }
        if (localResult is Result.Success) return localResult

        val remoteResult = executeRemote { remoteDataSource.getEpisodeById(id) }
        if (remoteResult is Result.Success) {
            val ep = remoteResult.value
            executeLocal { localDataSource.saveEpisodes(listOf(ep)) }
            executeMemoryPut { memoryDataSource.put(memKey, ep) }
            return success(ep)
        }

        return failure(DomainError.NotFound)
    }

    override suspend fun syncEpisodes(): Result<Unit, DomainError> {
        return executeRemote { remoteDataSource.getEpisodes() }.onSuccess { eps ->
            executeLocal { localDataSource.saveEpisodes(eps) }
            executeMemoryPut { memoryDataSource.put(ALL_EPISODES_KEY, eps) }
        }.map { }
    }
}
