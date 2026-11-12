package com.dreamsoftware.simpsonsexplorer.infra.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor to simulate network failures and timeouts for testing resilience.
 * Can be controlled via a static flag for simplicity in this POC, or integrated with DataStore/Prefs.
 */
@Singleton
class NetworkSimulationInterceptor @Inject constructor() : Interceptor {

    companion object {
        var shouldSimulateError = false
        var errorType: NetworkErrorType = NetworkErrorType.NO_CONNECTION
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        if (shouldSimulateError) {
            when (errorType) {
                NetworkErrorType.NO_CONNECTION -> throw IOException("Simulated: No Internet Connection")
                NetworkErrorType.TIMEOUT -> throw IOException("Simulated: Socket Timeout Exception")
            }
        }
        return chain.proceed(chain.request())
    }

    enum class NetworkErrorType {
        NO_CONNECTION,
        TIMEOUT,
    }
}
