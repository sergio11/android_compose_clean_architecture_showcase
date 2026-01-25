package com.dreamsoftware.simpsonsexplorer.core.data.remote

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toDomainError(): DomainError = when (this) {
    is IOException -> DomainError.NetworkUnavailable
    is HttpException -> when (code()) {
        401 -> DomainError.Unauthorized
        404 -> DomainError.NotFound
        500 -> DomainError.ServerError
        else -> DomainError.Unknown
    }
    else -> DomainError.Unknown
}
