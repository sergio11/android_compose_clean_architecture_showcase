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
 * UseCase to retrieve a single character by ID with offline-first strategy.
 * Invoked with: useCase(id, onSuccess, onFailure)
 */
class GetCharacterDetailUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Int, Character>() {

    override suspend fun execute(params: Int): Result<Character, DomainError> {
        return characterRepository.getCharacterById(params)
    }
}
