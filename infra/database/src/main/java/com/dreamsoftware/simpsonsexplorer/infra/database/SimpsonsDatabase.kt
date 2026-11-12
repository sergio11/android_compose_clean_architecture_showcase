package com.dreamsoftware.simpsonsexplorer.infra.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.CharacterDao
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.EpisodeDao
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.EpisodeEntity

@Database(
    entities = [CharacterEntity::class, EpisodeEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class SimpsonsDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun episodeDao(): EpisodeDao
}
