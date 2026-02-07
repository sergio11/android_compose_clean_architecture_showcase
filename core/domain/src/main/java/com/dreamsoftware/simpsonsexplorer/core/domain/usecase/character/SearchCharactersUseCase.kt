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
 * UseCase to search characters by name with offline-first strategy.
 * Invoked with: useCase(query, onSuccess, onFailure)
 */
class SearchCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<String, List<Character>>() {

    override suspend fun execute(params: String): Result<List<Character>, DomainError> {
        return characterRepository.getAllCharacters().map { characters ->
            if (params.isBlank()) {
                characters
            } else {
                characters.filter { it.name.contains(params, ignoreCase = true) }
            }
        }
    }
}
