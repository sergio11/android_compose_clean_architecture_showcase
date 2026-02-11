package com.dreamsoftware.simpsonsexplorer.core.data.network

/**
 * Interface to check network connectivity status.
 */
interface NetworkStatus {
    /**
     * Returns true if the device is currently online.
     */
    fun isOnline(): Boolean
}
