package com.dreamsoftware.simpsonsexplorer.infra.network.di

import com.dreamsoftware.simpsonsexplorer.core.data.network.NetworkStatus
import com.dreamsoftware.simpsonsexplorer.infra.network.SimpsonsApiService
import com.dreamsoftware.simpsonsexplorer.infra.network.connectivity.NetworkStatusImpl
import com.dreamsoftware.simpsonsexplorer.infra.network.interceptor.NetworkSimulationInterceptor
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindNetworkStatus(networkStatusImpl: NetworkStatusImpl): NetworkStatus

    companion object {
        private const val BASE_URL = "https://simpsons-explorer-api.com/" // Placeholder for POC
        private val json = Json { ignoreUnknownKeys = true }

        @Provides
        @Singleton
        fun provideOkHttpClient(
            simulationInterceptor: NetworkSimulationInterceptor
        ): OkHttpClient = OkHttpClient.Builder()
            .addInterceptor(simulationInterceptor)
            .build()

        @Provides
        @Singleton
        fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        @Provides
        @Singleton
        fun provideSimpsonsApiService(retrofit: Retrofit): SimpsonsApiService =
            retrofit.create(SimpsonsApiService::class.java)
    }
}
