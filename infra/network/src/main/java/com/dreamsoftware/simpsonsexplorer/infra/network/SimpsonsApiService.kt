package com.dreamsoftware.simpsonsexplorer.infra.network

import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.PaginatedResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for The Simpsons API.
 * The public API always returns 20 items per page.
 */
interface SimpsonsApiService {

    @GET("characters")
    suspend fun getCharacters(
        @Query("page") page: Int? = null,
    ): PaginatedResponse<CharacterDto>

    @GET("characters/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto

    @GET("episodes")
    suspend fun getEpisodes(
        @Query("page") page: Int? = null,
    ): PaginatedResponse<EpisodeDto>

    @GET("episodes/{id}")
    suspend fun getEpisodeById(@Path("id") id: Int): EpisodeDto
}
