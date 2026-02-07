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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for SearchCharactersUseCase
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchCharactersUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: SearchCharactersUseCase

    private val testCharacters = listOf(
        Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            origin = "Springfield",
            imageUrl = "https://example.com/homer.png",
            episodes = listOf("S01E01")
        ),
        Character(
            id = 2,
            name = "Marge Simpson",
            status = "Alive",
            occupation = "Housewife",
            gender = "Female",
            origin = "Springfield",
            imageUrl = "https://example.com/marge.png",
            episodes = listOf("S01E01")
        ),
        Character(
            id = 3,
            name = "Bart Simpson",
            status = "Alive",
            occupation = "Student",
            gender = "Male",
            origin = "Springfield",
            imageUrl = "https://example.com/bart.png",
            episodes = listOf("S01E02")
        )
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = SearchCharactersUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `invoke calls onSuccess with all characters when query is blank`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(testCharacters)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase("", { capturedResult = it }, { capturedError = it })

        assertEquals(testCharacters, capturedResult)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onSuccess with matching characters when query matches`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(testCharacters)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase("Homer", { capturedResult = it }, { capturedError = it })

        assertEquals(1, capturedResult?.size)
        assertEquals("Homer Simpson", capturedResult?.first()?.name)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke is case insensitive when searching`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(testCharacters)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase("bart", { capturedResult = it }, { capturedError = it })

        assertEquals(1, capturedResult?.size)
        assertEquals("Bart Simpson", capturedResult?.first()?.name)
    }

    @Test
    fun `invoke calls onSuccess with empty list when no characters match`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Success(testCharacters)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase("NotExisting", { capturedResult = it }, { capturedError = it })

        assertTrue(capturedResult?.isEmpty() == true)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository fails`() = runTest {
        coEvery { characterRepository.getAllCharacters() } returns Result.Failure(DomainError.NetworkUnavailable)

        var capturedResult: List<Character>? = null
        var capturedError: DomainError? = null

        useCase("Homer", { capturedResult = it }, { capturedError = it })

        assertEquals(null, capturedResult)
        assertEquals(DomainError.NetworkUnavailable, capturedError)
    }
}
