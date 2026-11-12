package com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote

import com.dreamsoftware.simpsonsexplorer.core.data.exception.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException as RetrofitHttpException

/**
 * Base class for remote DataSources providing centralized dispatcher management
 * and exception translation to technical exceptions.
 *
 * DataSources throw technical exceptions, which are then caught by Repositories
 * and mapped to domain errors (ROP).
 */
abstract class BaseRemoteDataSource(
    protected val dispatcher: CoroutineDispatcher,
) {

    /**
     * Executes a remote call on the configured dispatcher.
     * Translates infrastructure exceptions to technical domain exceptions.
     *
     * @param block Suspend code block to execute
     * @return Result of the operation
     * @throws NetworkUnavailableException when there is no connectivity
     * @throws UnauthorizedException when server returns 401
     * @throws NotFoundException when server returns 404
     * @throws ServerErrorException when server returns 5xx
     * @throws NetworkTimeoutException when request times out
     * @throws HttpException for other HTTP errors
     * @throws DataMappingException when data parsing fails
     */
    protected suspend fun <T> executeRemoteCall(
        block: suspend () -> T,
    ): T = try {
        withContext(dispatcher) { block() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw translateToTechnicalException(e)
    }

    /**
     * Executes a remote call that may return null.
     * Throws NotFoundException when result is null.
     *
     * @param block Suspend code block to execute
     * @return Non-null result
     * @throws NotFoundException when result is null
     * @throws NetworkUnavailableException when there is no connectivity
     * @throws UnauthorizedException when server returns 401
     * @throws ServerErrorException when server returns 5xx
     * @throws NetworkTimeoutException when request times out
     */
    protected suspend fun <T> executeRemoteCallOrThrow(
        block: suspend () -> T?,
    ): T = try {
        withContext(dispatcher) { block() ?: throw NotFoundException("Resource not found") }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw translateToTechnicalException(e)
    }

    /**
     * Translates infrastructure exceptions to technical domain exceptions.
     * This provides a clean abstraction over the specific libraries used.
     */
    private fun translateToTechnicalException(throwable: Throwable): DataLayerException = when (throwable) {
        is DataLayerException -> throwable

        is SocketTimeoutException -> NetworkTimeoutException(cause = throwable)

        is IOException -> NetworkUnavailableException(cause = throwable)

        is RetrofitHttpException -> translateHttpException(throwable)

        else -> HttpException(
            message = throwable.message ?: "Unknown network error",
            httpCode = -1,
            cause = throwable,
        )
    }

    private fun translateHttpException(e: RetrofitHttpException): NetworkException = when (e.code()) {
        HTTP_UNAUTHORIZED -> UnauthorizedException(cause = e)

        HTTP_NOT_FOUND -> NotFoundException(cause = e)

        in HTTP_SERVER_ERROR_RANGE -> ServerErrorException(
            httpCode = e.code(),
            message = "Server error: ${e.code()}",
            cause = e,
        )

        else -> HttpException(
            httpCode = e.code(),
            message = "HTTP error: ${e.code()}",
            cause = e,
        )
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_NOT_FOUND = 404
        val HTTP_SERVER_ERROR_RANGE = 500..599
    }
}
