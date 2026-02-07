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
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for ToggleFavoriteUseCase
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ToggleFavoriteUseCaseTest {

    @MockK
    private lateinit var characterRepository: CharacterRepository

    private lateinit var useCase: ToggleFavoriteUseCase

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = ToggleFavoriteUseCase(characterRepository, Dispatchers.IO)
    }

    @Test
    fun `invoke calls onSuccess when setting favorite to true`() = runTest {
        coEvery { characterRepository.updateFavoriteStatus(1, true) } returns Result.Success(Unit)

        var capturedSuccess = false
        var capturedError: DomainError? = null

        useCase(ToggleFavoriteParams(1, true), { capturedSuccess = true }, { capturedError = it })

        assertEquals(true, capturedSuccess)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onSuccess when setting favorite to false`() = runTest {
        coEvery { characterRepository.updateFavoriteStatus(1, false) } returns Result.Success(Unit)

        var capturedSuccess = false
        var capturedError: DomainError? = null

        useCase(ToggleFavoriteParams(1, false), { capturedSuccess = true }, { capturedError = it })

        assertEquals(true, capturedSuccess)
        assertEquals(null, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository fails with network error`() = runTest {
        coEvery { characterRepository.updateFavoriteStatus(1, true) } returns Result.Failure(DomainError.NetworkUnavailable)

        var capturedSuccess = false
        var capturedError: DomainError? = null

        useCase(ToggleFavoriteParams(1, true), { capturedSuccess = true }, { capturedError = it })

        assertEquals(false, capturedSuccess)
        assertEquals(DomainError.NetworkUnavailable, capturedError)
    }

    @Test
    fun `invoke calls onFailure when repository fails with unknown error`() = runTest {
        coEvery { characterRepository.updateFavoriteStatus(1, true) } returns Result.Failure(DomainError.Unknown)

        var capturedSuccess = false
        var capturedError: DomainError? = null

        useCase(ToggleFavoriteParams(1, true), { capturedSuccess = true }, { capturedError = it })

        assertEquals(false, capturedSuccess)
        assertEquals(DomainError.Unknown, capturedError)
    }

    @Test
    fun `invoke handles different character ids`() = runTest {
        coEvery { characterRepository.updateFavoriteStatus(5, true) } returns Result.Success(Unit)

        var capturedSuccess = false
        var capturedError: DomainError? = null

        useCase(ToggleFavoriteParams(5, true), { capturedSuccess = true }, { capturedError = it })

        assertEquals(true, capturedSuccess)
        assertEquals(null, capturedError)
    }
}
