package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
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
class SyncCharactersUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: SyncCharactersUseCase

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = SyncCharactersUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `execute returns success when repository syncs`() = runTest {
        coEvery { characterRepository.syncCharacters() } returns Result.Success(Unit)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Success)
    }

    @Test
    fun `execute propagates repository failure`() = runTest {
        coEvery { characterRepository.syncCharacters() } returns Result.Failure(DomainError.NoConnection)

        val result = useCase.execute(Unit)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NoConnection, (result as Result.Failure).error)
    }
}
