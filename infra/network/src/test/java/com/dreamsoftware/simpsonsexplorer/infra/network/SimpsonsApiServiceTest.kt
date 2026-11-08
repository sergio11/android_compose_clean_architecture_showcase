package com.dreamsoftware.simpsonsexplorer.infra.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

@ExperimentalCoroutinesApi
class SimpsonsApiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: SimpsonsApiService
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SimpsonsApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `getCharacters returns list of characters from server`() = runTest {
        val responseBody = """
            [
                {
                    "id": 1,
                    "name": "Homer Simpson",
                    "status": "Alive",
                    "occupation": "Safety Inspector",
                    "gender": "Male",
                    "origin": "Springfield",
                    "imageUrl": "https://example.com/homer.png",
                    "episodes": ["S01E01"]
                }
            ]
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(responseBody).setResponseCode(200))

        val characters = apiService.getCharacters()

        assertEquals(1, characters.size)
        assertEquals("Homer Simpson", characters[0].name)
    }

    @Test
    fun `getCharacterById returns character from server`() = runTest {
        val responseBody = """
            {
                "id": 1,
                "name": "Homer Simpson",
                "status": "Alive",
                "occupation": "Safety Inspector",
                "gender": "Male",
                "origin": "Springfield",
                "imageUrl": "https://example.com/homer.png",
                "episodes": ["S01E01"]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(responseBody).setResponseCode(200))

        val character = apiService.getCharacterById(1)

        assertEquals("Homer Simpson", character.name)
    }
}
