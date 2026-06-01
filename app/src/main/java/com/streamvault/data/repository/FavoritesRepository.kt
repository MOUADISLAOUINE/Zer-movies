package com.streamvault.data.repository

import com.streamvault.data.db.FavoriteDao
import com.streamvault.data.model.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(
    private val favoriteDao: FavoriteDao
) {
    fun getAllFavorites(): Flow<List<FavoriteEntity>> {
        return favoriteDao.getAllFavorites()
    }

    fun getFavoritesByType(type: String): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavoritesByType(type)
    }

    fun isFavorite(id: String): Flow<Boolean> {
        return favoriteDao.isFavorite(id)
    }

    suspend fun getFavoriteById(id: String): FavoriteEntity? {
        return favoriteDao.getFavoriteById(id)
    }

    suspend fun addToFavorites(entity: FavoriteEntity) {
        favoriteDao.insert(entity)
    }

    suspend fun removeFromFavorites(id: String) {
        favoriteDao.deleteById(id)
    }
}
