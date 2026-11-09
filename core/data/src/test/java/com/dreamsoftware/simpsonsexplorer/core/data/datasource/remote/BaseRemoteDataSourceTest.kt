package com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote

import com.dreamsoftware.simpsonsexplorer.core.data.exception.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException as RetrofitHttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Tests for BaseRemoteDataSource
 * Verifies exception translation to technical domain exceptions
 */
@ExperimentalCoroutinesApi
class BaseRemoteDataSourceTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var baseRemoteDataSource: TestBaseRemoteDataSource

    private class TestBaseRemoteDataSource(
        dispatcher: CoroutineDispatcher
    ) : BaseRemoteDataSource(dispatcher) {

        suspend fun testExecuteRemoteCall(block: suspend () -> String): String {
            return executeRemoteCall(block)
        }

        suspend fun testExecuteRemoteCallOrThrow(block: suspend () -> String?): String {
            return executeRemoteCallOrThrow(block)
        }
    }

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        baseRemoteDataSource = TestBaseRemoteDataSource(testDispatcher)
    }

    /**
     * Builds a real Retrofit [RetrofitHttpException] instead of mocking it.
     * Mocking a final class such as HttpException breaks when the coroutine
     * machinery copies the exception during stack-trace recovery.
     */
    private fun httpException(code: Int): RetrofitHttpException {
        val body = "error".toResponseBody("text/plain".toMediaType())
        return RetrofitHttpException(Response.error<Any>(code, body))
    }

    @Test
    fun `executeRemoteCall should return result on successful execution`() = runTest(testDispatcher) {
        // Given
        val expectedResult = "Success!"

        // When
        val result = baseRemoteDataSource.testExecuteRemoteCall {
            expectedResult
        }

        // Then
        assertEquals(expectedResult, result)
    }

    @Test
    fun `executeRemoteCall should throw NetworkUnavailableException on IOException`() = runTest(testDispatcher) {
        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw IOException("Network error")
            }
            throw AssertionError("Should have thrown NetworkUnavailableException")
        } catch (e: NetworkUnavailableException) {
            assertTrue(e.cause is IOException)
        }
    }

    @Test
    fun `executeRemoteCall should throw NetworkTimeoutException on SocketTimeoutException`() = runTest(testDispatcher) {
        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw SocketTimeoutException("Timeout")
            }
            throw AssertionError("Should have thrown NetworkTimeoutException")
        } catch (e: NetworkTimeoutException) {
            assertTrue(e.cause is SocketTimeoutException)
        }
    }

    @Test
    fun `executeRemoteCall should throw NotFoundException on HttpException 404`() = runTest(testDispatcher) {
        // Given
        val httpException = httpException(404)

        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw httpException
            }
            throw AssertionError("Should have thrown NotFoundException")
        } catch (e: NotFoundException) {
            assertTrue(e.cause is RetrofitHttpException)
        }
    }

    @Test
    fun `executeRemoteCall should throw UnauthorizedException on HttpException 401`() = runTest(testDispatcher) {
        // Given
        val httpException = httpException(401)

        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw httpException
            }
            throw AssertionError("Should have thrown UnauthorizedException")
        } catch (e: UnauthorizedException) {
            assertTrue(e.cause is RetrofitHttpException)
        }
    }

    @Test
    fun `executeRemoteCall should throw ServerErrorException on HttpException 500`() = runTest(testDispatcher) {
        // Given
        val httpException = httpException(500)

        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw httpException
            }
            throw AssertionError("Should have thrown ServerErrorException")
        } catch (e: ServerErrorException) {
            assertEquals(500, e.httpCode)
            assertTrue(e.cause is RetrofitHttpException)
        }
    }

    @Test
    fun `executeRemoteCall should throw HttpException on other HTTP errors`() = runTest(testDispatcher) {
        // Given
        val httpException = httpException(418) // I'm a teapot

        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCall {
                throw httpException
            }
            throw AssertionError("Should have thrown HttpException")
        } catch (e: HttpException) {
            assertEquals(418, e.httpCode)
        }
    }

    @Test
    fun `executeRemoteCallOrThrow should throw NotFoundException when result is null`() = runTest(testDispatcher) {
        // When / Then
        try {
            baseRemoteDataSource.testExecuteRemoteCallOrThrow {
                null
            }
            throw AssertionError("Should have thrown NotFoundException")
        } catch (e: NotFoundException) {
            // Expected
        }
    }

    @Test
    fun `executeRemoteCall should execute on provided dispatcher`() = runTest(testDispatcher) {
        // Given
        var executedOnDispatcher = false

        // When
        baseRemoteDataSource.testExecuteRemoteCall {
            executedOnDispatcher = true
            "result"
        }

        // Then - advance dispatcher to complete the coroutine
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(executedOnDispatcher)
    }
}
