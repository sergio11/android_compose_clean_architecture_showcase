package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import javax.inject.Inject

/**
 * Characters-specific implementation of [DomainErrorMessageMapper].
 */
class CharactersErrorMessageMapper @Inject constructor(
    stringProvider: IStringProvider,
) : DomainErrorMessageMapper(stringProvider) {
    override fun getNotFoundErrorMessageResId(): Int = R.string.no_characters_found
}
