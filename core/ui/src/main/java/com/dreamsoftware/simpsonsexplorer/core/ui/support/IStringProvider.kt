package com.dreamsoftware.simpsonsexplorer.core.ui.support

import androidx.annotation.StringRes

/**
 * Interface for providing strings from resources.
 */
interface IStringProvider {
    /**
     * Returns a localized string from the application's package's default string table.
     * @param resId Resource id for the string
     * @return The string data associated with the resource
     */
    fun getString(@StringRes resId: Int): String
}
