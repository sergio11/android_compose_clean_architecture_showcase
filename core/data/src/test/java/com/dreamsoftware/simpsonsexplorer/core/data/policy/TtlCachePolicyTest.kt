package com.dreamsoftware.simpsonsexplorer.core.data.policy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TtlCachePolicyTest {

    @Test
    fun `cache is valid when the entry is newer than the ttl`() {
        val policy = TtlCachePolicy(ttlMillis = 60_000)

        assertTrue(policy.isCacheValid(System.currentTimeMillis()))
    }

    @Test
    fun `cache is invalid when the entry is older than the ttl`() {
        val policy = TtlCachePolicy(ttlMillis = 1_000)

        assertFalse(policy.isCacheValid(System.currentTimeMillis() - 10_000))
    }

    @Test
    fun `cache is invalid when the entry is exactly the ttl old`() {
        val policy = TtlCachePolicy(ttlMillis = 1_000)
        val lastUpdated = System.currentTimeMillis() - 1_000

        assertFalse(policy.isCacheValid(lastUpdated))
    }
}
