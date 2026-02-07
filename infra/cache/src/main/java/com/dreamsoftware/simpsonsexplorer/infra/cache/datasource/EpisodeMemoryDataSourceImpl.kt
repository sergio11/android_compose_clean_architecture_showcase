package com.dreamsoftware.simpsonsexplorer.infra.cache.datasource

import com.dreamsoftware.simpsonsexplorer.core.domain.datasource.EpisodeMemoryDataSource
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Episode
import com.dreamsoftware.simpsonsexplorer.infra.cache.MemoryDataSource

class EpisodeMemoryDataSourceImpl : EpisodeMemoryDataSource {

    private val listCache = MemoryDataSource<String, List<Episode>>(maxSize = 50)
    private val itemCache = MemoryDataSource<String, Episode>(maxSize = 100)

    override fun getEpisodes(key: String): List<Episode>? =
        listCache.get(key)

    override fun saveEpisodes(key: String, episodes: List<Episode>) {
        listCache.put(key, episodes)
    }

    override fun getEpisode(key: String): Episode? =
        itemCache.get(key)

    override fun saveEpisode(key: String, episode: Episode) {
        itemCache.put(key, episode)
    }

    override fun clear() {
        listCache.clear()
        itemCache.clear()
    }
}
