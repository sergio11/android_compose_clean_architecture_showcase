package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.BaseUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * UseCase to retrieve all episodes with offline-first strategy.
 * Invoked with: useCase(Unit, onSuccess, onFailure)
 */
class GetEpisodesUseCase @Inject constructor(
    private val episodeRepository: EpisodeRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Unit, List<Episode>>() {

    override suspend fun execute(params: Unit): Result<List<Episode>, DomainError> {
        return episodeRepository.getAllEpisodes()
    }
}

/**
 * UseCase to retrieve a single episode by ID.
 * Invoked with: useCase(id, onSuccess, onFailure)
 */
class GetEpisodeDetailUseCase @Inject constructor(
    private val episodeRepository: EpisodeRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Int, Episode>() {

    override suspend fun execute(params: Int): Result<Episode, DomainError> {
        return episodeRepository.getEpisodeById(params)
    }
}
