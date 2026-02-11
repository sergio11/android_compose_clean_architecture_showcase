package com.dreamsoftware.simpsonsexplorer.core.data.policy

/**
 * Interface to define cache validation rules.
 */
interface CachePolicy {
    /**
     * Checks if the cache is still valid based on the last updated timestamp.
     */
    fun isCacheValid(lastUpdated: Long): Boolean
}

/**
 * Default implementation of CachePolicy using a Time-To-Live (TTL).
 */
class TtlCachePolicy(private val ttlMillis: Long) : CachePolicy {
    override fun isCacheValid(lastUpdated: Long): Boolean {
        val currentTime = System.currentTimeMillis()
        return (currentTime - lastUpdated) < ttlMillis
    }
}
