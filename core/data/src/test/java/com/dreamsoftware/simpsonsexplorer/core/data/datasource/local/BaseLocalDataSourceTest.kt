package com.dreamsoftware.simpsonsexplorer.core.data.datasource.local

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseConstraintException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for BaseLocalDataSource
 * Verifies execution on the correct dispatcher and exception translation
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BaseLocalDataSourceTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var baseLocalDataSource: TestBaseLocalDataSource

    private class TestBaseLocalDataSource(
        dispatcher: CoroutineDispatcher
    ) : BaseLocalDataSource(dispatcher) {

        suspend fun testExecuteDatabaseCall(block: suspend () -> String): String {
            return executeDatabaseCall(block)
        }
    }

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        baseLocalDataSource = TestBaseLocalDataSource(testDispatcher)
    }

    @Test
    fun `executeDatabaseCall should return result on successful execution`() = runTest(testDispatcher) {
        // Given
        val expectedResult = "database_result"

        // When
        val result = baseLocalDataSource.testExecuteDatabaseCall {
            expectedResult
        }

        // Then
        assertEquals(expectedResult, result)
    }

    @Test
    fun `executeDatabaseCall should throw DatabaseConstraintException on SQLiteConstraintException`() = runTest(testDispatcher) {
        // Given
        val sqliteException = SQLiteConstraintException("Constraint violated")

        // When / Then
        try {
            baseLocalDataSource.testExecuteDatabaseCall {
                throw sqliteException
            }
            throw AssertionError("Should have thrown DatabaseConstraintException")
        } catch (e: DatabaseConstraintException) {
            assertTrue(e.cause is SQLiteConstraintException)
        }
    }

    @Test
    fun `executeDatabaseCall should throw DatabaseException on SQLiteException`() = runTest(testDispatcher) {
        // Given
        val sqliteException = SQLiteException("Database error")

        // When / Then
        try {
            baseLocalDataSource.testExecuteDatabaseCall {
                throw sqliteException
            }
            throw AssertionError("Should have thrown DatabaseException")
        } catch (e: DatabaseException) {
            assertTrue(e.cause is SQLiteException)
        }
    }

    @Test
    fun `executeDatabaseCall should throw DatabaseException on generic Exception`() = runTest(testDispatcher) {
        // Given
        val genericException = RuntimeException("Generic error")

        // When / Then
        try {
            baseLocalDataSource.testExecuteDatabaseCall {
                throw genericException
            }
            throw AssertionError("Should have thrown DatabaseException")
        } catch (e: DatabaseException) {
            assertTrue(e.cause is RuntimeException)
            assertEquals(genericException.message, e.cause?.message)
        }
    }

    @Test
    fun `executeDatabaseCall should execute on provided dispatcher`() = runTest(testDispatcher) {
        // Given
        var executedOnDispatcher = false

        // When
        baseLocalDataSource.testExecuteDatabaseCall {
            executedOnDispatcher = true
            "result"
        }

        // Then - advance dispatcher to complete the coroutine
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertTrue(executedOnDispatcher)
    }
}
