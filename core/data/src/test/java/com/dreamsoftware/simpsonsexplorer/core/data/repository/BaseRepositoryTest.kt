package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.exception.NetworkUnavailableException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NotFoundException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.ServerErrorException
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Tests for BaseRepository helpers and technical exception mapping (ROP).
 */
class BaseRepositoryTest {

    private lateinit var repository: TestRepository

    private class TestRepository : BaseRepository() {
        fun <T> successOf(value: T): Result<T, DomainError> = success(value)

        fun <T> failureOf(error: DomainError): Result<T, DomainError> = failure(error)

        suspend fun <T> local(block: suspend () -> T): Result<T, DomainError> = executeLocal(block)

        suspend fun <T> remote(block: suspend () -> T): Result<T, DomainError> = executeRemote(block)
    }

    @Before
    fun setUp() {
        repository = TestRepository()
    }

    @Test
    fun `success helper creates Success result`() {
        val result = repository.successOf("test_value")

        assertTrue(result is Result.Success)
        assertEquals("test_value", (result as Result.Success).value)
    }

    @Test
    fun `failure helper creates Failure result`() {
        val result = repository.failureOf<String>(DomainError.NotFound)

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NotFound, (result as Result.Failure).error)
    }

    @Test
    fun `executeLocal returns Success on successful execution`() = runBlocking {
        val result = repository.local { 42 }

        assertTrue(result is Result.Success)
        assertEquals(42, (result as Result.Success).value)
    }

    @Test
    fun `executeLocal maps NetworkUnavailableException`() = runBlocking {
        val result = repository.local<String> { throw NetworkUnavailableException("No network") }

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `executeRemote returns Success on successful execution`() = runBlocking {
        val result = repository.remote { "remote_value" }

        assertTrue(result is Result.Success)
        assertEquals("remote_value", (result as Result.Success).value)
    }

    @Test
    fun `executeRemote maps NotFoundException to NotFound`() = runBlocking {
        val result = repository.remote<String> { throw NotFoundException("Missing") }

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NotFound, (result as Result.Failure).error)
    }

    @Test
    fun `executeRemote maps ServerErrorException to ServerError`() = runBlocking {
        val result = repository.remote<String> { throw ServerErrorException("Boom", 500) }

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.ServerError, (result as Result.Failure).error)
    }

    @Test
    fun `executeRemote maps IOException to NetworkUnavailable`() = runBlocking {
        val result = repository.remote<String> { throw IOException("No connection") }

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.NetworkUnavailable, (result as Result.Failure).error)
    }

    @Test
    fun `executeRemote maps unknown exception to Unknown`() = runBlocking {
        val result = repository.remote<String> { throw IllegalStateException("Unexpected") }

        assertTrue(result is Result.Failure)
        assertEquals(DomainError.Unknown, (result as Result.Failure).error)
    }
}
