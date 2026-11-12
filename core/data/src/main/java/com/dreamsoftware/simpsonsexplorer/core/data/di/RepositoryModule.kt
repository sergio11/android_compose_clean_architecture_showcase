package com.dreamsoftware.simpsonsexplorer.core.data.di

import com.dreamsoftware.simpsonsexplorer.core.data.repository.CharacterRepositoryImpl
import com.dreamsoftware.simpsonsexplorer.core.data.repository.EpisodeRepositoryImpl
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.CharacterRepository
import com.dreamsoftware.simpsonsexplorer.core.domain.repository.EpisodeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCharacterRepository(
        impl: CharacterRepositoryImpl,
    ): CharacterRepository

    @Binds
    @Singleton
    abstract fun bindEpisodeRepository(
        impl: EpisodeRepositoryImpl,
    ): EpisodeRepository
}
