package com.dreamsoftware.simpsonsexplorer.core.data.datasource

import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode

/**
 * In-memory DataSource for temporary caching
 */
interface MemoryDataSource {
    fun get(key: String): Any?
    fun put(key: String, value: Any)

    fun getCharacters(key: String): List<Character>?
    fun putCharacters(key: String, characters: List<Character>)
    fun getCharacter(id: Int): Character?
    fun putCharacter(character: Character)

    fun getEpisodes(key: String): List<Episode>?
    fun putEpisodes(key: String, episodes: List<Episode>)
    fun getEpisode(id: Int): Episode?
    fun putEpisode(episode: Episode)

    fun clear()
}
