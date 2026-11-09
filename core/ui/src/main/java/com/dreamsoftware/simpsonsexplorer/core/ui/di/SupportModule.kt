package com.dreamsoftware.simpsonsexplorer.core.ui.di

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.ui.support.CharacterDetailErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.CharactersErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.EpisodesErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.FavoritesErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IStringProvider
import com.dreamsoftware.simpsonsexplorer.core.ui.support.SearchErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.support.StringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing support-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SupportModule {

    /**
     * Binds [StringProviderImpl] to [IStringProvider].
     */
    @Binds
    @Singleton
    abstract fun bindStringProvider(stringProviderImpl: StringProviderImpl): IStringProvider

    companion object {
        /**
         * Provides [CharactersErrorMessageMapper] with [CharactersErrorMapper] qualifier.
         */
        @Provides
        @Singleton
        @CharactersErrorMapper
        fun provideCharactersErrorMapper(stringProvider: IStringProvider): IErrorMessageMapper<DomainError> =
            CharactersErrorMessageMapper(stringProvider)

        /**
         * Provides [EpisodesErrorMessageMapper] with [EpisodesErrorMapper] qualifier.
         */
        @Provides
        @Singleton
        @EpisodesErrorMapper
        fun provideEpisodesErrorMapper(stringProvider: IStringProvider): IErrorMessageMapper<DomainError> =
            EpisodesErrorMessageMapper(stringProvider)

        /**
         * Provides [SearchErrorMessageMapper] with [SearchErrorMapper] qualifier.
         */
        @Provides
        @Singleton
        @SearchErrorMapper
        fun provideSearchErrorMapper(stringProvider: IStringProvider): IErrorMessageMapper<DomainError> =
            SearchErrorMessageMapper(stringProvider)

        /**
         * Provides [FavoritesErrorMessageMapper] with [FavoritesErrorMapper] qualifier.
         */
        @Provides
        @Singleton
        @FavoritesErrorMapper
        fun provideFavoritesErrorMapper(stringProvider: IStringProvider): IErrorMessageMapper<DomainError> =
            FavoritesErrorMessageMapper(stringProvider)

        /**
         * Provides [CharacterDetailErrorMessageMapper] with [CharacterDetailErrorMapper] qualifier.
         */
        @Provides
        @Singleton
        @CharacterDetailErrorMapper
        fun provideCharacterDetailErrorMapper(stringProvider: IStringProvider): IErrorMessageMapper<DomainError> =
            CharacterDetailErrorMessageMapper(stringProvider)
    }
}
