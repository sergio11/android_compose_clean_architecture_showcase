package com.dreamsoftware.simpsonsexplorer.core.data.exception

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DataLayerExceptionsTest {

    private val cause = IOException("root cause")

    @Test
    fun `network exceptions expose their messages and causes`() {
        val exceptions = listOf(
            NetworkUnavailableException(),
            NetworkUnavailableException("custom", cause),
            UnauthorizedException(),
            UnauthorizedException("custom", cause),
            NotFoundException(),
            NotFoundException("custom", cause),
            NetworkTimeoutException(),
            NetworkTimeoutException("custom", cause),
            DatabaseException(),
            DatabaseException("custom", cause),
            LocalDataNotFoundException(),
            LocalDataNotFoundException("custom", cause),
            DatabaseConstraintException(),
            DatabaseConstraintException("custom", cause),
            CacheException(),
            CacheException("custom", cause),
            DataMappingException(),
            DataMappingException("custom", cause),
        )

        exceptions.forEach { assertTrue(it is DataLayerException) }
        assertSame(cause, NetworkUnavailableException("custom", cause).cause)
        assertEquals("custom", NotFoundException("custom", cause).message)
    }

    @Test
    fun `server and http exceptions expose their status codes`() {
        val serverError = ServerErrorException(httpCode = 500)
        val httpError = HttpException(httpCode = 418)

        assertEquals(500, serverError.httpCode)
        assertEquals("Server error occurred", serverError.message)
        assertEquals(418, httpError.httpCode)
        assertEquals("HTTP error occurred", httpError.message)
    }

    @Test
    fun `exception hierarchy is preserved`() {
        assertTrue(NetworkUnavailableException() is NetworkException)
        assertTrue(DatabaseException() is LocalStorageException)
    }
}
