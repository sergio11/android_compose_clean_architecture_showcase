package com.dreamsoftware.simpsonsexplorer.core.data.di

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.LocalDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.RemoteDataSource
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.local.LocalDataSourceImpl
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.memory.MemoryDataSourceImpl
import com.dreamsoftware.simpsonsexplorer.core.data.datasource.remote.RemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides DataSource implementations
 * with their injected dependencies (including dispatchers)
 */
@Module(includes = [DispatcherModule::class])
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(
        impl: RemoteDataSourceImpl,
    ): RemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLocalDataSource(
        impl: LocalDataSourceImpl,
    ): LocalDataSource

    @Binds
    @Singleton
    abstract fun bindMemoryDataSource(
        impl: MemoryDataSourceImpl,
    ): MemoryDataSource
}
