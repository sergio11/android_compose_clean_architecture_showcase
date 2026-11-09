package com.dreamsoftware.simpsonsexplorer.infra.network.interceptor

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import java.io.IOException

class NetworkSimulationInterceptorTest {

    private val interceptor = NetworkSimulationInterceptor()
    private val chain = mockk<Interceptor.Chain>()
    private val request = Request.Builder().url("https://thesimpsonsapi.com/api/characters").build()

    @Before
    fun setUp() {
        NetworkSimulationInterceptor.shouldSimulateError = false
        NetworkSimulationInterceptor.errorType = NetworkSimulationInterceptor.NetworkErrorType.NO_CONNECTION
        every { chain.request() } returns request
    }

    @After
    fun tearDown() {
        NetworkSimulationInterceptor.shouldSimulateError = false
        NetworkSimulationInterceptor.errorType = NetworkSimulationInterceptor.NetworkErrorType.NO_CONNECTION
    }

    @Test
    fun `passes the request through when simulation is disabled`() {
        val expected = mockk<Response>()
        every { chain.proceed(request) } returns expected

        val response = interceptor.intercept(chain)

        assertSame(expected, response)
        verify { chain.proceed(request) }
    }

    @Test
    fun `throws a no connection error when simulated`() {
        NetworkSimulationInterceptor.shouldSimulateError = true
        NetworkSimulationInterceptor.errorType = NetworkSimulationInterceptor.NetworkErrorType.NO_CONNECTION

        val error = assertThrows(IOException::class.java) { interceptor.intercept(chain) }

        assertEquals("Simulated: No Internet Connection", error.message)
    }

    @Test
    fun `throws a timeout error when simulated`() {
        NetworkSimulationInterceptor.shouldSimulateError = true
        NetworkSimulationInterceptor.errorType = NetworkSimulationInterceptor.NetworkErrorType.TIMEOUT

        val error = assertThrows(IOException::class.java) { interceptor.intercept(chain) }

        assertEquals("Simulated: Socket Timeout Exception", error.message)
    }
}
