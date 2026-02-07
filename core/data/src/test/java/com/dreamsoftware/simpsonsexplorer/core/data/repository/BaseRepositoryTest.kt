package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.exception.NetworkUnavailableException
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests for BaseRepository
 * Verifies ROP helper methods and exception handling
 */
class BaseRepositoryTest {

    private lateinit var repository: TestRepository

    private class TestRepository : BaseRepository()

    @Before
    fun setUp() {
        repository = TestRepository()
    }

    @Test
    fun `runCatchingDomainSuspend should return Success on successful execution`() {
        // Given
        val expectedResult = "test_value"

        // When
        val result = repository.runCatchingDomainSuspend {
            expectedResult
        }

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedResult, (result as Result.Success).value)
    }

    @Test
    fun `runCatchingDomainSuspend should return Failure on DataLayerException`() {
        // When
        val result = repository.runCatchingDomainSuspend {
            throw NetworkUnavailableException("No network")
        }

        // Then
        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `runSyncOperation should return Success on successful execution`() {
        // Given
        val expectedValue = 42

        // When
        val result = repository.runSyncOperation {
            expectedValue
        }

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedValue, (result as Result.Success).value)
    }

    @Test
    fun `runSyncOperation should return Failure on DataLayerException`() {
        // When
        val result = repository.runSyncOperation {
            throw NetworkUnavailableException("Sync failed")
        }

        // Then
        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `success helper should create Success result`() {
        // Given
        val value = "success_value"

        // When
        val result = repository.success(value)

        // Then
        assertTrue(result is Result.Success)
        assertEquals(value, (result as Result.Success).value)
    }

    @Test
    fun `failure helper should create Failure result`() {
        // Given
        val error = DomainError.NotFound

        // When
        val result = repository.failure<String>(error)

        // Then
        assertTrue(result is Result.Failure)
        assertEquals(error, (result as Result.Failure).error)
    }

    @Test
    fun `successUnit should create Success with Unit value`() {
        // When
        val result = repository.successUnit()

        // Then
        assertTrue(result is Result.Success)
        assertEquals(Unit, (result as Result.Success).value)
    }
}
