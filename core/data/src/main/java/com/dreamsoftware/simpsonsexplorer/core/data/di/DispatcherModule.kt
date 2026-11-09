package com.dreamsoftware.simpsonsexplorer.core.data.di

import com.dreamsoftware.simpsonsexplorer.core.domain.di.DefaultDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.di.IoDispatcher
import com.dreamsoftware.simpsonsexplorer.core.domain.di.MainDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

/**
 * Hilt module that provides the coroutine dispatchers.
 * Qualifiers are declared in the domain module to avoid framework coupling there.
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {

    @Provides
    @Singleton
    @IoDispatcher
    fun providesIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    @DefaultDispatcher
    fun providesDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @Singleton
    @MainDispatcher
    fun providesMainDispatcher(): CoroutineDispatcher = Dispatchers.Main
}
