package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetCharacterDetailUseCase
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetCharacterDetailUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: GetCharacterDetailUseCase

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

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetCharacterDetailUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `invoke calls onSuccess when character is found`() = runTest {
        coEvery { characterRepository.getCharacterById(1) } returns Result.Success(testCharacter)

        var capturedResult: Character? = null
        var capturedError: DomainError? = null

        useCase(1, { capturedResult = it }, { capturedError = it })

        assertEquals(testCharacter, capturedResult)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onFailure when character is not found`() = runTest {
        coEvery { characterRepository.getCharacterById(999) } returns Result.Failure(DomainError.NotFound)

        var capturedResult: Character? = null
        var capturedError: DomainError? = null

        useCase(999, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NotFound, capturedError)
    }

    @Test
    fun `invoke calls onFailure when network is unavailable`() = runTest {
        coEvery { characterRepository.getCharacterById(1) } returns Result.Failure(DomainError.NetworkUnavailable)

        var capturedResult: Character? = null
        var capturedError: DomainError? = null

        useCase(1, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NetworkUnavailable, capturedError)
    }

    @Test
    fun `invoke calls onFailure when server error occurs`() = runTest {
        coEvery { characterRepository.getCharacterById(1) } returns Result.Failure(DomainError.ServerError)

        var capturedResult: Character? = null
        var capturedError: DomainError? = null

        useCase(1, { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.ServerError, capturedError)
    }
}
