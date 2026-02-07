package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.BaseUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * UseCase to toggle the favorite status of a character.
 * Invoked with: useCase(params, onSuccess, onFailure)
 */
class ToggleFavoriteUseCase @Inject constructor(
    private val characterRepository: CharacterRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<ToggleFavoriteParams, Unit>() {

    override suspend fun execute(params: ToggleFavoriteParams): Result<Unit, DomainError> {
        return characterRepository.updateFavoriteStatus(params.id, params.isFavorite)
    }
}

data class ToggleFavoriteParams(
    val id: Int,
    val isFavorite: Boolean
)
