package com.dreamsoftware.simpsonsexplorer.core.data.datasource.local

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.CacheException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.DataLayerException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseConstraintException
import com.dreamsoftware.simpsonsexplorer.core.data.exception.DatabaseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Base class for local DataSources providing execution on the appropriate
 * dispatcher for database operations and translating SQLite exceptions
 * to technical domain exceptions.
 * 
 * DataSources throw technical exceptions, which are then caught by Repositories
 * and mapped to domain errors (ROP).
 */
abstract class BaseLocalDataSource(
    protected val dispatcher: CoroutineDispatcher
) {

    /**
     * Executes a database operation on the configured dispatcher.
     * Translates SQLite exceptions to technical domain exceptions.
     *
     * @param block Suspend code block to execute
     * @return Result of the operation
     * @throws DatabaseException when database operation fails
     * @throws DatabaseConstraintException when constraint is violated
     * @throws CacheException when cache operation fails
     */
    protected suspend fun <T> executeDatabaseCall(
        block: suspend () -> T
    ): T = try {
        withContext(dispatcher) { block() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw translateToTechnicalException(e)
    }

    /**
     * Translates SQLite and other local storage exceptions to technical domain exceptions.
     */
    private fun translateToTechnicalException(throwable: Throwable): DataLayerException {
        return when (throwable) {
            is DataLayerException -> throwable
            is SQLiteConstraintException -> DatabaseConstraintException(cause = throwable)
            is SQLiteException -> DatabaseException(cause = throwable)
            else -> DatabaseException(
                message = throwable.message ?: "Unknown database error",
                cause = throwable
            )
        }
    }
}
