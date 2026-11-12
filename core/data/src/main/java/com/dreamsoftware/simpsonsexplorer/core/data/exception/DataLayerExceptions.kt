package com.dreamsoftware.simpsonsexplorer.core.data.exception

/**
 * Base class for all technical exceptions in the data layer.
 * These exceptions represent infrastructure/technical failures that occur
 * before domain logic is applied.
 */
abstract class DataLayerException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

// ==================== NETWORK EXCEPTIONS ====================

/**
 * Base class for network-related exceptions.
 * Thrown when operations fail due to network connectivity or API issues.
 */
abstract class NetworkException(
    message: String,
    cause: Throwable? = null,
) : DataLayerException(message, cause)

/**
 * Thrown when there is no network connectivity.
 */
class NetworkUnavailableException(
    message: String = "Network connection is not available",
    cause: Throwable? = null,
) : NetworkException(message, cause)

/**
 * Thrown when the server returns a 401 Unauthorized response.
 */
class UnauthorizedException(
    message: String = "Authentication failed",
    cause: Throwable? = null,
) : NetworkException(message, cause)

/**
 * Thrown when the server returns a 404 Not Found response.
 */
class NotFoundException(
    message: String = "Resource not found",
    cause: Throwable? = null,
) : NetworkException(message, cause)

/**
 * Thrown when the server returns a 5xx error response.
 */
class ServerErrorException(
    message: String = "Server error occurred",
    val httpCode: Int,
    cause: Throwable? = null,
) : NetworkException(message, cause)

/**
 * Thrown for any other HTTP error not covered above.
 */
class HttpException(
    message: String = "HTTP error occurred",
    val httpCode: Int,
    cause: Throwable? = null,
) : NetworkException(message, cause)

/**
 * Thrown when a network request times out.
 */
class NetworkTimeoutException(
    message: String = "Network request timed out",
    cause: Throwable? = null,
) : NetworkException(message, cause)

// ==================== LOCAL/DATABASE EXCEPTIONS ====================

/**
 * Base class for local storage/database related exceptions.
 * Thrown when operations fail due to database or cache issues.
 */
abstract class LocalStorageException(
    message: String,
    cause: Throwable? = null,
) : DataLayerException(message, cause)

/**
 * Thrown when a database operation fails.
 */
class DatabaseException(
    message: String = "Database operation failed",
    cause: Throwable? = null,
) : LocalStorageException(message, cause)

/**
 * Thrown when trying to access data that doesn't exist in local storage.
 */
class LocalDataNotFoundException(
    message: String = "Data not found in local storage",
    cause: Throwable? = null,
) : LocalStorageException(message, cause)

/**
 * Thrown when a database constraint is violated.
 */
class DatabaseConstraintException(
    message: String = "Database constraint violated",
    cause: Throwable? = null,
) : LocalStorageException(message, cause)

/**
 * Thrown when cache operation fails.
 */
class CacheException(
    message: String = "Cache operation failed",
    cause: Throwable? = null,
) : LocalStorageException(message, cause)

// ==================== MAPPING/PARSING EXCEPTIONS ====================

/**
 * Thrown when data mapping or parsing fails.
 */
class DataMappingException(
    message: String = "Failed to map data",
    cause: Throwable? = null,
) : DataLayerException(message, cause)
