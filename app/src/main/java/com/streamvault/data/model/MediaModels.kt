package com.streamvault.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// ─── API Response Models ───

data class MediaListResponse(
    val page: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = 24,
    val total: Int = 0,
    @SerializedName("total_pages")
    val totalPages: Int = 1,
    val items: List<MediaItemDto> = emptyList()
)

data class EpisodeListResponse(
    val items: List<EpisodeDto> = emptyList()
)

data class MediaItemDto(
    @SerializedName("tmdb_id")
    val tmdbId: String? = null,
    @SerializedName("imdb_id")
    val imdbId: String? = null,
    val title: String = "",
    val year: String = "",
    @SerializedName("poster_url")
    val posterUrl: String = "",
    val rating: String = "",
    val genre: String = "",
    val popularity: String = "",
    val type: String = "movie",
    @SerializedName("embed_url")
    val embedUrl: String = ""
)

data class EpisodeDto(
    @SerializedName("show_tmdb_id")
    val showTmdbId: String? = null,
    @SerializedName("season_number")
    val seasonNumber: Int = 1,
    @SerializedName("episode_number")
    val episodeNumber: Int = 1,
    @SerializedName("episode_title")
    val episodeTitle: String = "",
    @SerializedName("air_date")
    val airDate: String = "",
    @SerializedName("show_title")
    val showTitle: String = "",
    @SerializedName("show_imdb_id")
    val showImdbId: String? = null,
    val type: String = "episode",
    @SerializedName("embed_url")
    val embedUrl: String = "",
    @SerializedName("poster_url")
    val posterUrl: String = ""
)

data class StatsResponse(
    val status: String? = null,
    val movies: Int = 0,
    val shows: Int = 0,
    val episodes: Int = 0
)

// ─── Room Entities ───

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey
    val id: String,
    val title: String = "",
    val year: String = "",
    val posterUrl: String = "",
    val rating: String = "",
    val genre: String = "",
    val type: String = "movie",
    val imdbId: String? = null,
    val tmdbId: String? = null,
    val embedUrl: String = "",
    val popularity: String = "",
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toMediaItem() = MediaItem(
        id = id,
        title = title,
        year = year,
        posterUrl = posterUrl,
        rating = rating,
        genre = genre,
        type = type,
        imdbId = imdbId,
        tmdbId = tmdbId,
        embedUrl = embedUrl,
        popularity = popularity
    )

    companion object {
        fun fromDto(dto: MediaItemDto): MediaItemEntity {
            val id = dto.imdbId ?: dto.tmdbId ?: dto.title.hashCode().toString()
            return MediaItemEntity(
                id = id,
                title = dto.title,
                year = dto.year,
                posterUrl = dto.posterUrl,
                rating = dto.rating,
                genre = dto.genre,
                type = dto.type,
                imdbId = dto.imdbId,
                tmdbId = dto.tmdbId,
                embedUrl = dto.embedUrl,
                popularity = dto.popularity
            )
        }
    }
}

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey
    val id: String,
    val title: String = "",
    val posterUrl: String = "",
    val type: String = "movie",
    val progressSeconds: Double = 0.0,
    val durationSeconds: Double = 0.0,
    val season: Int = 0,
    val episode: Int = 0,
    val episodeTitle: String = "",
    val imdbId: String? = null,
    val tmdbId: String? = null,
    val embedUrl: String = "",
    val lastWatched: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val id: String,
    val title: String = "",
    val posterUrl: String = "",
    val type: String = "movie",
    val imdbId: String? = null,
    val tmdbId: String? = null,
    val embedUrl: String = "",
    val rating: String = "",
    val year: String = "",
    val genre: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey
    val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

// ─── Domain Models ───

data class MediaItem(
    val id: String,
    val title: String = "",
    val year: String = "",
    val posterUrl: String = "",
    val rating: String = "",
    val genre: String = "",
    val type: String = "movie",
    val imdbId: String? = null,
    val tmdbId: String? = null,
    val embedUrl: String = "",
    val popularity: String = ""
)

data class Episode(
    val showTitle: String = "",
    val showTmdbId: String? = null,
    val showImdbId: String? = null,
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val episodeTitle: String = "",
    val airDate: String = "",
    val embedUrl: String = "",
    val posterUrl: String = ""
)
