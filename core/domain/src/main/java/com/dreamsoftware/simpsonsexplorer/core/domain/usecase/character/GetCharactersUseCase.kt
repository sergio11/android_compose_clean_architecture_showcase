package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.BaseUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * UseCase to retrieve all characters with offline-first strategy.
 * Invoked with: useCase(Unit, onSuccess, onFailure)
 */
class GetCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Unit, List<Character>>() {

    override suspend fun execute(params: Unit): Result<List<Character>, DomainError> {
        return characterRepository.getAllCharacters()
    }
}
