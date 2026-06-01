package com.streamvault.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.streamvault.data.model.FavoriteEntity
import com.streamvault.data.model.MediaItemEntity
import com.streamvault.data.model.RecentSearchEntity
import com.streamvault.data.model.WatchHistoryEntity

@Database(
    entities = [
        MediaItemEntity::class,
        WatchHistoryEntity::class,
        FavoriteEntity::class,
        RecentSearchEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaItemDao(): MediaItemDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentSearchDao(): RecentSearchDao
}
