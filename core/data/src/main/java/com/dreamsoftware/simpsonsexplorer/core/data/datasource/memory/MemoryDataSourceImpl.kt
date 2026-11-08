package com.dreamsoftware.simpsonsexplorer.core.data.datasource.memory

import com.dreamsoftware.simpsonsexplorer.core.data.datasource.MemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.cache.MemoryDataSource as InfraMemoryCache
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryDataSourceImpl @Inject constructor(
    private val cache: InfraMemoryCache<String, Any>
) : MemoryDataSource {

    companion object {
        private const val CHARACTERS_KEY_PREFIX = "characters_"
        private const val EPISODES_KEY_PREFIX = "episodes_"
        private const val CHARACTER_KEY_PREFIX = "character_"
        private const val EPISODE_KEY_PREFIX = "episode_"
    }

    override fun get(key: String): Any? = cache.get(key)

    override fun put(key: String, value: Any) {
        cache.put(key, value)
    }

    override fun getCharacters(key: String): List<Character>? {
        @Suppress("UNCHECKED_CAST")
        return cache.get("$CHARACTERS_KEY_PREFIX$key") as? List<Character>
    }

    override fun putCharacters(key: String, characters: List<Character>) {
        cache.put("$CHARACTERS_KEY_PREFIX$key", characters)
    }

    override fun getCharacter(id: Int): Character? {
        return cache.get("$CHARACTER_KEY_PREFIX$id") as? Character
    }

    override fun putCharacter(character: Character) {
        cache.put("$CHARACTER_KEY_PREFIX${character.id}", character)
    }

    override fun getEpisodes(key: String): List<Episode>? {
        @Suppress("UNCHECKED_CAST")
        return cache.get("$EPISODES_KEY_PREFIX$key") as? List<Episode>
    }

    override fun putEpisodes(key: String, episodes: List<Episode>) {
        cache.put("$EPISODES_KEY_PREFIX$key", episodes)
    }

    override fun getEpisode(id: Int): Episode? {
        return cache.get("$EPISODE_KEY_PREFIX$id") as? Episode
    }

    override fun putEpisode(episode: Episode) {
        cache.put("$EPISODE_KEY_PREFIX${episode.id}", episode)
    }

    override fun clear() {
        cache.clear()
    }
}
