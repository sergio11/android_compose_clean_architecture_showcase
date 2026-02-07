package com.dreamsoftware.simpsonsexplorer.core.data.repository

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.data.remote.toDomainError

/**
 * Base repository with common helpers to reduce boilerplate.
 */
open class BaseRepository {
    protected fun <T> success(value: T): Result<T, DomainError> = Result.Success(value)
    protected fun <T> failure(error: DomainError): Result<T, DomainError> = Result.Failure(error)

    protected suspend fun <T> runCatchingDomainSuspend(block: suspend () -> T): Result<T, DomainError> {
        return try {
            Result.Success(block())
        } catch (e: Throwable) {
            Result.Failure(e.toDomainError())
        }
    }

    protected suspend fun runSyncOperation(block: suspend () -> Unit): Result<Unit, DomainError> {
        return try {
            block()
            Result.Success(Unit)
        } catch (e: Throwable) {
            Result.Failure(e.toDomainError())
        }
    }
}
