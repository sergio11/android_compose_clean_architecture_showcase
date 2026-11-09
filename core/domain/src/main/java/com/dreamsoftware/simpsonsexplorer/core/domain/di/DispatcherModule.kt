package com.dreamsoftware.simpsonsexplorer.core.domain.di

import javax.inject.Qualifier

/**
 * Qualifiers for the coroutine dispatchers used across the app.
 * The Hilt provider lives in the data layer so the domain module stays framework free.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
