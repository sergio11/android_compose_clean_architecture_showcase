package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.local.CachedData
import com.dreamsoftware.simpsonsexplorer.core.data.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Tests for CharacterRepositoryImpl
 * Verifies that technical exceptions are correctly mapped to domain errors (ROP)
 * and that repositories use BaseRepository helpers with single exit point.
 */
class CharacterRepositoryImplTest {

    @MockK
    private lateinit var remoteDataSource: RemoteDataSource

    @MockK
    private lateinit var localDataSource: LocalDataSource

    @MockK
    private lateinit var memoryDataSource: MemoryDataSource

    @MockK
    private lateinit var cachePolicy: CachePolicy

    @MockK
    private lateinit var networkStatus: NetworkStatus

    private lateinit var repository: CharacterRepository

    private val testCharacter = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        origin = "Springfield",
        imageUrl = "https://example.com/homer.png",
        episodes = listOf("S01E01", "S01E02")
    )

    private val testCharacters = listOf(
        testCharacter,
        Character(
            id = 2,
            name = "Marge Simpson",
            status = "Alive",
            occupation = "Housewife",
            gender = "Female",
            origin = "Springfield",
            imageUrl = "https://example.com/marge.png",
            episodes = listOf("S01E01")
        )
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        repository = CharacterRepositoryImpl(
            remoteDataSource,
            localDataSource,
            memoryDataSource,
            cachePolicy,
            networkStatus
        )
    }

    @Test
    fun `getAllCharacters returns from memory when available`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns testCharacters

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
    }

    @Test
    fun `getAllCharacters returns from local when memory misses and cache is valid`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        val cachedData = CachedData(testCharacters, System.currentTimeMillis())
        coEvery { localDataSource.getAllCharacters() } returns cachedData
        every { cachePolicy.isCacheValid(any()) } returns true
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
        coVerify { localDataSource.getAllCharacters() }
        verify { memoryDataSource.put("all_characters", testCharacters) }
    }

    @Test
    fun `getAllCharacters fetches from remote when local misses and online`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        coEvery { localDataSource.getAllCharacters() } returns null
        every { networkStatus.isOnline() } returns true
        coEvery { remoteDataSource.getCharacters() } returns testCharacters
        coEvery { localDataSource.saveCharacters(testCharacters) } just runs
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
        coVerify { remoteDataSource.getCharacters() }
    }

    @Test
    fun `getAllCharacters returns stale local when local is stale and offline`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        val cachedData = CachedData(testCharacters, 1000L) // Stale
        coEvery { localDataSource.getAllCharacters() } returns cachedData
        every { cachePolicy.isCacheValid(any()) } returns false
        every { networkStatus.isOnline() } returns false
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
        coVerify { localDataSource.getAllCharacters() }
    }

    @Test
    fun `getAllCharacters returns NoConnection when local misses and offline`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        coEvery { localDataSource.getAllCharacters() } returns null
        every { networkStatus.isOnline() } returns false

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NoConnection, (result as Result.Failure).error)
    }

    @Test
    fun `getCharacterById returns from memory when available`() = runBlocking {
        val memKey = "character_1"
        every { memoryDataSource.get(memKey) } returns testCharacter

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify(exactly = 0) { localDataSource.getCharacterById(any()) }
        coVerify(exactly = 0) { remoteDataSource.getCharacterById(any()) }
    }

    @Test
    fun `getCharacterById returns from local when memory misses and cache is valid`() = runBlocking {
        val memKey = "character_1"
        every { memoryDataSource.get(memKey) } returns null
        val cachedData = CachedData(testCharacter, System.currentTimeMillis())
        coEvery { localDataSource.getCharacterById(1) } returns cachedData
        every { cachePolicy.isCacheValid(any()) } returns true
        every { memoryDataSource.put(memKey, testCharacter) } just runs

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify { localDataSource.getCharacterById(1) }
        verify { memoryDataSource.put(memKey, testCharacter) }
    }

    @Test
    fun `getCharacterById fetches from remote when local misses and online`() = runBlocking {
        val memKey = "character_1"
        every { memoryDataSource.get(memKey) } returns null
        coEvery { localDataSource.getCharacterById(1) } returns null
        every { networkStatus.isOnline() } returns true
        coEvery { remoteDataSource.getCharacterById(1) } returns testCharacter
        coEvery { localDataSource.saveCharacters(listOf(testCharacter)) } just runs
        every { memoryDataSource.put(memKey, testCharacter) } just runs

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify { remoteDataSource.getCharacterById(1) }
    }

    @Test
    fun `getCharacterById returns stale local when local is stale and offline`() = runBlocking {
        val memKey = "character_1"
        every { memoryDataSource.get(memKey) } returns null
        val cachedData = CachedData(testCharacter, 1000L) // Stale
        coEvery { localDataSource.getCharacterById(1) } returns cachedData
        every { cachePolicy.isCacheValid(any()) } returns false
        every { networkStatus.isOnline() } returns false
        every { memoryDataSource.put(memKey, testCharacter) } just runs

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify { localDataSource.getCharacterById(1) }
    }

    @Test
    fun `getCharacterById returns NoConnection when local misses and offline`() = runBlocking {
        val memKey = "character_1"
        every { memoryDataSource.get(memKey) } returns null
        coEvery { localDataSource.getCharacterById(1) } returns null
        every { networkStatus.isOnline() } returns false

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NoConnection, (result as Result.Failure).error)
    }

    @Test
    fun `syncCharacters fetches from remote and saves locally`() = runBlocking {
        coEvery { remoteDataSource.getCharacters() } returns testCharacters
        coEvery { localDataSource.saveCharacters(testCharacters) } just runs
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.syncCharacters()

        assertTrue(result is Result.Success)
        coVerify { remoteDataSource.getCharacters() }
        coVerify { localDataSource.saveCharacters(testCharacters) }
    }

    @Test
    fun `syncCharacters returns error when remote throws IOException`() = runBlocking {
        coEvery { remoteDataSource.getCharacters() } throws IOException("No connection")

        val result = repository.syncCharacters()

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `getFavoriteCharacters returns local favorites`() = runBlocking {
        coEvery { localDataSource.getFavoriteCharacters() } returns listOf(testCharacter)

        val result = repository.getFavoriteCharacters()

        assertTrue(result is Result.Success)
        assertEquals(listOf(testCharacter), (result as Result.Success).value)
    }

    @Test
    fun `updateFavoriteStatus updates local data source`() = runBlocking {
        coEvery { localDataSource.updateFavoriteStatus(1, true) } just runs

        val result = repository.updateFavoriteStatus(1, true)

        assertTrue(result is Result.Success)
        coVerify { localDataSource.updateFavoriteStatus(1, true) }
    }
}
