package com.dreamsoftware.simpsonsexplorer.core.domain.usecase

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Base UseCase class that enforces Railway Oriented Programming pattern.
 * Provides two invocation patterns:
 * 1. With lambdas: invoke(params, onSuccess, onFailure)
 * 2. Returning Result: execute(params)
 */
abstract class BaseUseCase<in Params, out T> {

    protected abstract val dispatcher: CoroutineDispatcher

    protected abstract suspend fun execute(params: Params): Result<T, DomainError>

    suspend operator fun invoke(
        params: Params,
        onSuccess: (T) -> Unit,
        onFailure: (DomainError) -> Unit
    ) {
        withContext(dispatcher) {
            execute(params).fold(onSuccess, onFailure)
        }
    }
}
