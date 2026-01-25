package com.dreamsoftware.simpsonsexplorer.infra.cache

import android.util.LruCache

class MemoryDataSource<K : Any, V : Any>(maxSize: Int = 100) {

    private val cache = LruCache<K, V>(maxSize)

    fun get(key: K): V? = cache.get(key)

    fun put(key: K, value: V) {
        cache.put(key, value)
    }

    fun remove(key: K) {
        cache.remove(key)
    }

    fun clear() {
        cache.evictAll()
    }
}
