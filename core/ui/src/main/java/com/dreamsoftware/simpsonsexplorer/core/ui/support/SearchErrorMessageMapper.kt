package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import javax.inject.Inject

/**
 * Search-specific implementation of [DomainErrorMessageMapper].
 */
class SearchErrorMessageMapper @Inject constructor(
    stringProvider: IStringProvider,
) : DomainErrorMessageMapper(stringProvider) {
    override fun getNotFoundErrorMessageResId(): Int = R.string.no_results_found
}
