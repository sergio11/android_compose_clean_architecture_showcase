package com.dreamsoftware.simpsonsexplorer.infra.cache.datasource

import com.dreamsoftware.simpsonsexplorer.core.domain.datasource.CharacterMemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.infra.cache.MemoryDataSource

class CharacterMemoryDataSourceImpl : CharacterMemoryDataSource {

    private val listCache = MemoryDataSource<String, List<Character>>(maxSize = 50)
    private val itemCache = MemoryDataSource<String, Character>(maxSize = 100)

    override fun getCharacters(key: String): List<Character>? =
        listCache.get(key)

    override fun saveCharacters(key: String, characters: List<Character>) {
        listCache.put(key, characters)
    }

    override fun getCharacter(key: String): Character? =
        itemCache.get(key)

    override fun saveCharacter(key: String, character: Character) {
        itemCache.put(key, character)
    }

    override fun clear() {
        listCache.clear()
        itemCache.clear()
    }
}
