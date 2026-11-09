package com.dreamsoftware.simpsonsexplorer.core.domain.network

/**
 * Domain port used to query device connectivity.
 * Implemented by the network infrastructure module.
 */
interface NetworkStatus {
    fun isOnline(): Boolean
}
