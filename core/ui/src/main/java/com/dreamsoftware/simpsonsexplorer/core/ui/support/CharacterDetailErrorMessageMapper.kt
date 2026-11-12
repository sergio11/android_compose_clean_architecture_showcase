package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import javax.inject.Inject

/**
 * Character Detail-specific implementation of [DomainErrorMessageMapper].
 */
class CharacterDetailErrorMessageMapper @Inject constructor(
    stringProvider: IStringProvider,
) : DomainErrorMessageMapper(stringProvider) {
    override fun getNotFoundErrorMessageResId(): Int = R.string.character_not_found
}
