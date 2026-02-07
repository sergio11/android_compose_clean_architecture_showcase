package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.Dispatchers

/**
 * Unit tests for GetCharactersUseCase
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetCharactersUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: GetCharactersUseCase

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
        useCase = GetCharactersUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `invoke calls onSuccess when repository returns characters`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(testCharacters)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(testCharacters, capturedResult)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository returns network error`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Failure(DomainError.NetworkUnavailable)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NetworkUnavailable, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository returns not found error`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Failure(DomainError.NotFound)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NotFound, capturedError)
    }

    @Test
    fun `invoke calls onSuccess with empty list when repository returns empty`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(emptyList())

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase(Unit, { capturedResult = it }, { capturedError = it })

        assertTrue(capturedResult?.isEmpty() == true)
        assertEquals(null, capturedError)
    }
}
