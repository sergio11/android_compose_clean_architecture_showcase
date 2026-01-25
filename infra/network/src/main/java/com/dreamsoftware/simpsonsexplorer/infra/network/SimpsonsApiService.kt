package com.dreamsoftware.simpsonsexplorer.infra.network

import com.dreamsoftware.simpsonsexplorer.infra.network.dto.ApiResponse
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.CharacterDto
import com.dreamsoftware.simpsonsexplorer.infra.network.dto.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SimpsonsApiService {

    @GET("characters")
    suspend fun getCharacters(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = 20
    ): ApiResponse<List<CharacterDto>>

    @GET("characters/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): ApiResponse<CharacterDto>

    @GET("episodes")
    suspend fun getEpisodes(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = 20
    ): ApiResponse<List<EpisodeDto>>

    @GET("episodes/{id}")
    suspend fun getEpisodeById(@Path("id") id: Int): ApiResponse<EpisodeDto>
}
