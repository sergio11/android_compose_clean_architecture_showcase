package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.designsystem.R

/**
 * Base implementation of [IErrorMessageMapper] for [DomainError].
 */
open class DomainErrorMessageMapper(
    private val stringProvider: IStringProvider
) : IErrorMessageMapper<DomainError> {
    
    override fun map(error: DomainError): String {
        val resId = when (error) {
            is DomainError.NetworkUnavailable, is DomainError.NoConnection -> R.string.error_no_internet
            is DomainError.NotFound -> getNotFoundErrorMessageResId()
            is DomainError.ServerError -> R.string.error_server
            is DomainError.Unauthorized -> R.string.error_unauthorized
            is DomainError.Unknown -> R.string.error_unknown
        }
        return stringProvider.getString(resId)
    }

    /**
     * Can be overridden by subclasses to provide a specific "Not Found" message.
     */
    open fun getNotFoundErrorMessageResId(): Int = R.string.error_not_found
}
