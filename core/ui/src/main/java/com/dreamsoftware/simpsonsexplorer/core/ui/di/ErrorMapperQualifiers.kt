package com.dreamsoftware.simpsonsexplorer.core.ui.di

import javax.inject.Qualifier

/**
 * Qualifier for Characters-specific error mapper.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CharactersErrorMapper

/**
 * Qualifier for Episodes-specific error mapper.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class EpisodesErrorMapper

/**
 * Qualifier for Search-specific error mapper.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearchErrorMapper

/**
 * Qualifier for Favorites-specific error mapper.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FavoritesErrorMapper

/**
 * Qualifier for Character Detail-specific error mapper.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CharacterDetailErrorMapper
