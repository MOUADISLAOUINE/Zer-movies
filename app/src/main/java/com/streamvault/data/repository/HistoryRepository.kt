package com.streamvault.data.repository

import com.streamvault.data.db.WatchHistoryDao
import com.streamvault.data.model.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    private val watchHistoryDao: WatchHistoryDao
) {
    fun getAllHistory(): Flow<List<WatchHistoryEntity>> {
        return watchHistoryDao.getAllHistory()
    }

    fun getRecentHistory(limit: Int = 20): Flow<List<WatchHistoryEntity>> {
        return watchHistoryDao.getRecentHistory(limit)
    }

    suspend fun getHistoryById(id: String): WatchHistoryEntity? {
        return watchHistoryDao.getHistoryById(id)
    }

    suspend fun saveProgress(entity: WatchHistoryEntity) {
        watchHistoryDao.insert(entity)
    }

    suspend fun deleteHistoryItem(id: String) {
        watchHistoryDao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        watchHistoryDao.clearAll()
    }
}
