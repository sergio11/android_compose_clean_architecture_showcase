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
    fun `getCharacters returns paginated characters from server`() = runTest {
        val responseBody = """
            {
                "count": 1,
                "pages": 1,
                "results": [
                    {
                        "id": 1,
                        "name": "Homer Simpson",
                        "status": "Alive",
                        "occupation": "Safety Inspector",
                        "gender": "Male",
                        "age": 39,
                        "portrait_path": "/character/1.webp",
                        "description": "Homer Jay Simpson",
                        "phrases": ["D'oh!"]
                    }
                ]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(responseBody).setResponseCode(200))

        val response = apiService.getCharacters()

        assertEquals(1, response.results.size)
        assertEquals("Homer Simpson", response.results[0].name)
        assertEquals("/character/1.webp", response.results[0].portraitPath)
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
                "age": 39,
                "portrait_path": "/character/1.webp",
                "description": "Homer Jay Simpson",
                "phrases": ["D'oh!"]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(responseBody).setResponseCode(200))

        val character = apiService.getCharacterById(1)

        assertEquals("Homer Simpson", character.name)
        assertEquals(39, character.age)
    }
}
