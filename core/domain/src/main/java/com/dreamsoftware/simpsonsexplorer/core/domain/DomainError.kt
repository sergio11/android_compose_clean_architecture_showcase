package com.dreamsoftware.simpsonsexplorer.core.domain

sealed interface DomainError {
    data object NetworkUnavailable : DomainError
    data object NoConnection : DomainError
    data object NotFound : DomainError
    data object Unauthorized : DomainError
    data object ServerError : DomainError
    data object Unknown : DomainError
}
