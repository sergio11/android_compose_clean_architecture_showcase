package com.dreamsoftware.simpsonsexplorer.core.data.di

import com.dreamsoftware.simpsonsexplorer.core.data.policy.CachePolicy
import com.dreamsoftware.simpsonsexplorer.core.data.policy.TtlCachePolicy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PolicyModule {

    private const val DEFAULT_TTL = 5 * 60 * 1000L // 5 minutes

    @Provides
    @Singleton
    fun provideCachePolicy(): CachePolicy {
        return TtlCachePolicy(DEFAULT_TTL)
    }
}
