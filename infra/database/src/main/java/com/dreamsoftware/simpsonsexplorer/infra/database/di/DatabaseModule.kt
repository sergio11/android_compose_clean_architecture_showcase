package com.dreamsoftware.simpsonsexplorer.infra.database.di

import android.content.Context
import androidx.room.Room
import com.dreamsoftware.simpsonsexplorer.infra.database.SimpsonsDatabase
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.CharacterDao
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.EpisodeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSimpsonsDatabase(
        @ApplicationContext context: Context,
    ): SimpsonsDatabase = Room.databaseBuilder(
        context,
        SimpsonsDatabase::class.java,
        "simpsons_database",
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    @Provides
    fun provideCharacterDao(database: SimpsonsDatabase): CharacterDao = database.characterDao()

    @Provides
    fun provideEpisodeDao(database: SimpsonsDatabase): EpisodeDao = database.episodeDao()
}
