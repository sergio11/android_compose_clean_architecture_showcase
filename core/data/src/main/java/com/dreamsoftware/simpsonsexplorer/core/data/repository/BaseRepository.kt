package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NetworkUnavailableException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.NotFoundException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.ServerErrorException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.UnauthorizedException
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import java.io.IOException

/**
 * Base repository with common helpers to reduce boilerplate.
 * Enforces Railway Oriented Programming (ROP) with single exit point.
 */
open class BaseRepository {

    protected fun <T> success(value: T): Result<T, DomainError> = Result.Success(value)
    protected fun <T> failure(error: DomainError): Result<T, DomainError> = Result.Failure(error)

    protected fun <T> getFromMemory(key: String, memoryDataSource: MemoryDataSource): T? {
        return try {
            @Suppress("UNCHECKED_CAST")
            memoryDataSource.get(key) as? T
        } catch (_: Exception) {
            null
        }
    }

    protected suspend fun executeMemoryPut(block: suspend () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
            // Memory cache errors are non-critical
        }
    }

    protected suspend fun <T> executeLocal(block: suspend () -> T): Result<T, DomainError> {
        return try {
            Result.Success(block())
        } catch (e: Exception) {
            Result.Failure(e.toDomainError())
        }
    }

    protected suspend fun <T> executeRemote(block: suspend () -> T): Result<T, DomainError> {
        return try {
            Result.Success(block())
        } catch (e: Exception) {
            Result.Failure(e.toDomainError())
        }
    }

    protected fun Throwable.toDomainError(): DomainError = when (this) {
        is NetworkUnavailableException -> DomainError.NetworkUnavailable
        is NotFoundException -> DomainError.NotFound
        is UnauthorizedException -> DomainError.Unauthorized
        is ServerErrorException -> DomainError.ServerError
        is IOException -> DomainError.NetworkUnavailable
        else -> DomainError.Unknown
    }
}
