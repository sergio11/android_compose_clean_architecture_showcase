package com.dreamsoftware.simpsonsexplorer.core.ui.support

/**
 * Interface for mapping errors of type [T] to UI-friendly error messages.
 * @param T The type of the error to be mapped.
 */
interface IErrorMessageMapper<in T : Any> {
    /**
     * Maps an error of type [T] to a string message.
     * @param error The error to map.
     * @return A string representing the error message.
     */
    fun map(error: T): String
}
