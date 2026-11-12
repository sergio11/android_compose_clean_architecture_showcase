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

@OptIn(ExperimentalCoroutinesApi::class)
class GetFavoritesUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: GetFavoritesUseCase

    private val favorites = listOf(
        Character(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
        ),
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetFavoritesUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `execute returns the favorite characters from the repository`() = runTest {
        coEvery { characterRepository.getFavoriteCharacters() } returns Result.Success(favorites)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Success)
        assertEquals(favorites, (result as Result.Success).value)
    }

    @Test
    fun `execute propagates repository failures`() = runTest {
        coEvery { characterRepository.getFavoriteCharacters() } returns Result.Failure(DomainError.Unknown)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.Unknown, (result as Result.Failure).error)
    }

    @Test
    fun `invoke dispatches to the success callback`() = runTest {
        coEvery { characterRepository.getFavoriteCharacters() } returns Result.Success(favorites)
        var received: List<Character>? = null

        useCase(Unit, onSuccess = { received = it }, onFailure = {})

        assertEquals(favorites, received)
    }
}
