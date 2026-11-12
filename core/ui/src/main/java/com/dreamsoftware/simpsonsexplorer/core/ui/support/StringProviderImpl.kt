package com.dreamsoftware.simpsonsexplorer.core.ui.support

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Implementation of [IStringProvider] using Android's [Context].
 */
class StringProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : IStringProvider {
    override fun getString(resId: Int): String = context.getString(resId)
}
