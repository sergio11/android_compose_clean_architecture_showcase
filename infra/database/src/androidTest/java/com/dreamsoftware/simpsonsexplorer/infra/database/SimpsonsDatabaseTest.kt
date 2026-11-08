package com.dreamsoftware.simpsonsexplorer.infra.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dreamsoftware.simpsonsexplorer.infra.database.dao.CharacterDao
import com.dreamsoftware.simpsonsexplorer.infra.database.entity.CharacterEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class SimpsonsDatabaseTest {

    private lateinit var characterDao: CharacterDao
    private lateinit var db: SimpsonsDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, SimpsonsDatabase::class.java
        ).build()
        characterDao = db.characterDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeCharacterAndReadInList() = runTest {
        val character = CharacterEntity(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            origin = "Springfield",
            imageUrl = "https://example.com/homer.png",
            episodes = "S01E01,S01E02",
            isFavorite = false,
            lastUpdated = System.currentTimeMillis()
        )
        characterDao.insertCharacters(listOf(character))
        val byName = characterDao.getAllCharacters()
        assertEquals(byName[0].name, "Homer Simpson")
    }

    @Test
    fun toggleFavoriteUpdatesStatus() = runTest {
        val character = CharacterEntity(
            id = 1,
            name = "Homer Simpson",
            status = "Alive",
            occupation = "Safety Inspector",
            gender = "Male",
            origin = "Springfield",
            imageUrl = "https://example.com/homer.png",
            episodes = "S01E01",
            isFavorite = false,
            lastUpdated = System.currentTimeMillis()
        )
        characterDao.insertCharacters(listOf(character))
        characterDao.updateFavoriteStatus(1, true)
        
        val updated = characterDao.getCharacterById(1)
        assertTrue(updated?.isFavorite == true)
    }
}
