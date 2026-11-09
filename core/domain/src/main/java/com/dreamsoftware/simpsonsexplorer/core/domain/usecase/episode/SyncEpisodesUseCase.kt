package com.dreamsoftware.simpsonsexplorer.core.domain.usecase.episode

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.Result
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * UseCase that forces a synchronization of episodes with the remote API.
 */
class SyncEpisodesUseCase @Inject constructor(
    private val episodeRepository: EpisodeRepository,
    @IoDispatcher override val dispatcher: CoroutineDispatcher
) : BaseUseCase<Unit, Unit>() {

    override suspend fun execute(params: Unit): Result<Unit, DomainError> =
        episodeRepository.syncEpisodes()
}
