package com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toDomain
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.network.SimpsonsApiService
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of RemoteDataSource using BaseRemoteDataSource for
 * centralized error handling and dispatchers.
 * Throws technical exceptions on failure.
 */
@Singleton
class RemoteDataSourceImpl @Inject constructor(
    private val apiService: SimpsonsApiService,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseRemoteDataSource(dispatcher), RemoteDataSource {

    override suspend fun getCharacters(
        page: Int?,
        limit: Int?
    ): List<Character> = executeRemoteCall {
        apiService.getCharacters(page, limit).data.map { it.toDomain() }
    }

    override suspend fun getCharacterById(
        id: Int
    ): Character = executeRemoteCallOrThrow {
        apiService.getCharacterById(id).data.toDomain()
    }

    override suspend fun getEpisodes(
        page: Int?,
        limit: Int?
    ): List<Episode> = executeRemoteCall {
        apiService.getEpisodes(page, limit).data.map { it.toDomain() }
    }

    override suspend fun getEpisodeById(
        id: Int
    ): Episode = executeRemoteCallOrThrow {
        apiService.getEpisodeById(id).data.toDomain()
    }
}
