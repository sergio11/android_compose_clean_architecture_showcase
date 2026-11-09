package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * UseCase that forces a synchronization of characters with the remote API.
 */
class SyncCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Unit, Unit>() {

    override suspend fun execute(params: Unit): Result<Unit, DomainError> =
        characterRepository.syncCharacters()
}
