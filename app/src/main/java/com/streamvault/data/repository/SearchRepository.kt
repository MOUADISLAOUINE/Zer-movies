package com.streamvault.data.repository

import com.streamvault.data.db.RecentSearchDao
import com.streamvault.data.model.RecentSearchEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val recentSearchDao: RecentSearchDao
) {
    fun getRecentSearches(): Flow<List<RecentSearchEntity>> {
        return recentSearchDao.getRecentSearches()
    }

    suspend fun addRecentSearch(query: String) {
        recentSearchDao.insert(RecentSearchEntity(query = query))
    }

    suspend fun clearRecentSearches() {
        recentSearchDao.clearAll()
    }

    suspend fun removeRecentSearch(query: String) {
        recentSearchDao.deleteByQuery(query)
    }
}
