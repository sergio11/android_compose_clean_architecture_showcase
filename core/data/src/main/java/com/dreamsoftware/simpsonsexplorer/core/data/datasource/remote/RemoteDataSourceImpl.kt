package com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.mapper.toDomain
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.network.SimpsonsApiService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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
    @IoDispatcher dispatcher: CoroutineDispatcher,
) : BaseRemoteDataSource(dispatcher),
    RemoteDataSource {

    companion object {
        private const val FIRST_PAGE = 1
        private const val PAGE_BATCH_SIZE = 5
    }

    /**
     * Without a page, every page is fetched so the local cache holds the whole catalog.
     * With an explicit page, only that page is requested (future incremental paging).
     */
    override suspend fun getCharacters(page: Int?): List<Character> = executeRemoteCall {
        if (page != null) {
            return@executeRemoteCall apiService.getCharacters(page).results.map { it.toDomain() }
        }
        val firstPage = apiService.getCharacters(FIRST_PAGE)
        val remaining = fetchRemainingPages(firstPage.pages) { currentPage ->
            apiService.getCharacters(currentPage).results
        }
        (firstPage.results + remaining).map { it.toDomain() }
    }

    override suspend fun getCharacterById(id: Int): Character = executeRemoteCallOrThrow {
        apiService.getCharacterById(id).toDomain()
    }

    override suspend fun getEpisodes(page: Int?): List<Episode> = executeRemoteCall {
        if (page != null) {
            return@executeRemoteCall apiService.getEpisodes(page).results.map { it.toDomain() }
        }
        val firstPage = apiService.getEpisodes(FIRST_PAGE)
        val remaining = fetchRemainingPages(firstPage.pages) { currentPage ->
            apiService.getEpisodes(currentPage).results
        }
        (firstPage.results + remaining).map { it.toDomain() }
    }

    override suspend fun getEpisodeById(id: Int): Episode = executeRemoteCallOrThrow {
        apiService.getEpisodeById(id).toDomain()
    }

    /**
     * Fetches pages 2..[totalPages] in small concurrent batches to keep
     * the first synchronization fast without flooding the public API.
     */
    private suspend fun <T> fetchRemainingPages(
        totalPages: Int,
        fetchPage: suspend (Int) -> List<T>,
    ): List<T> = coroutineScope {
        val results = mutableListOf<T>()
        (FIRST_PAGE + 1..totalPages)
            .chunked(PAGE_BATCH_SIZE)
            .forEach { batch ->
                val batchResults = batch
                    .map { page -> async { fetchPage(page) } }
                    .awaitAll()
                batchResults.forEach { results += it }
            }
        results
    }
}
