package com.dreamsoftware.simpsonsexplorer.infra.cache.di

import com.dreamsoftware.simpsonsexplorer.infra.cache.MemoryDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CacheModule {

    private const val DEFAULT_CACHE_SIZE = 100

    @Provides
    @Singleton
    fun provideMemoryDataSource(): MemoryDataSource<String, Any> {
        return MemoryDataSource(DEFAULT_CACHE_SIZE)
    }
}
