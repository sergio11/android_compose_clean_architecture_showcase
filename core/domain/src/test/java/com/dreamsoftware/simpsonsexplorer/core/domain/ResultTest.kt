package com.dreamsoftware.simpsonsexplorer.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultTest {

    @Test
    fun `map Success should transform value`() {
        val result = Result.Success(5)
        val mapped = result.map { it * 2 }
        
        assertTrue(mapped is Result.Success)
        assertEquals(10, (mapped as Result.Success).value)
    }

    @Test
    fun `map Failure should return same failure`() {
        val result: Result<Int, DomainError> = Result.Failure(DomainError.NotFound)
        val mapped = result.map { it * 2 }
        
        assertTrue(mapped is Result.Failure)
        assertEquals(DomainError.NotFound, (mapped as Result.Failure).error)
    }

    @Test
    fun `fold should apply correct function`() {
        val success = Result.Success("test")
        val successMsg = success.fold(
            onSuccess = { "Success: $it" },
            onFailure = { "Error" }
        )
        assertEquals("Success: test", successMsg)

        val failure = Result.Failure(DomainError.ServerError)
        val failureMsg = failure.fold(
            onSuccess = { "Success" },
            onFailure = { "Error: $it" }
        )
        assertEquals("Error: ServerError", failureMsg)
    }
}
