package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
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
            memoryDataSource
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
    fun `getAllCharacters returns from local when memory misses`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        coEvery { localDataSource.getAllCharacters() } returns testCharacters
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
        coVerify { localDataSource.getAllCharacters() }
        verify { memoryDataSource.put("all_characters", testCharacters) }
    }

    @Test
    fun `getAllCharacters fetches from remote when local is empty`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        coEvery { localDataSource.getAllCharacters() } returns emptyList()
        coEvery { remoteDataSource.getCharacters() } returns testCharacters
        coEvery { localDataSource.saveCharacters(testCharacters) } just runs
        every { memoryDataSource.put("all_characters", testCharacters) } just runs

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Success)
        assertEquals(testCharacters, (result as Result.Success).value)
        coVerify { remoteDataSource.getCharacters() }
        coVerify { localDataSource.saveCharacters(testCharacters) }
    }

    @Test
    fun `getAllCharacters returns NetworkUnavailable on IOException`() = runBlocking {
        every { memoryDataSource.get("all_characters") } returns null
        coEvery { localDataSource.getAllCharacters() } returns emptyList()
        coEvery { remoteDataSource.getCharacters() } throws IOException("No connection")

        val result = repository.getAllCharacters()

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `getCharacterById returns from memory when available`() = runBlocking {
        every { memoryDataSource.get("character_1") } returns testCharacter

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify(exactly = 0) { localDataSource.getCharacterById(any()) }
        coVerify(exactly = 0) { remoteDataSource.getCharacterById(any()) }
    }

    @Test
    fun `getCharacterById returns from local when memory misses`() = runBlocking {
        every { memoryDataSource.get("character_1") } returns null
        coEvery { localDataSource.getCharacterById(1) } returns testCharacter
        every { memoryDataSource.put("character_1", testCharacter) } just runs

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify { localDataSource.getCharacterById(1) }
        verify { memoryDataSource.put("character_1", testCharacter) }
    }

    @Test
    fun `getCharacterById fetches from remote when local misses`() = runBlocking {
        every { memoryDataSource.get("character_1") } returns null
        coEvery { localDataSource.getCharacterById(1) } returns null
        coEvery { remoteDataSource.getCharacterById(1) } returns testCharacter
        coEvery { localDataSource.saveCharacters(listOf(testCharacter)) } just runs
        every { memoryDataSource.put("character_1", testCharacter) } just runs

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Success)
        assertEquals(testCharacter, (result as Result.Success).value)
        coVerify { remoteDataSource.getCharacterById(1) }
        coVerify { localDataSource.saveCharacters(listOf(testCharacter)) }
    }

    @Test
    fun `getCharacterById returns NetworkUnavailable on IOException`() = runBlocking {
        every { memoryDataSource.get("character_1") } returns null
        coEvery { localDataSource.getCharacterById(1) } returns null
        coEvery { remoteDataSource.getCharacterById(1) } throws IOException("No connection")

        val result = repository.getCharacterById(1)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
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
