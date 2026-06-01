package com.streamvault.data.api

import com.streamvault.data.model.EpisodeListResponse
import com.streamvault.data.model.MediaListResponse
import com.streamvault.data.model.StatsResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface VidApiService {

    @GET("movies/latest/page-{page}.json")
    suspend fun getLatestMovies(@Path("page") page: Int = 1): MediaListResponse

    @GET("tvshows/latest/page-{page}.json")
    suspend fun getLatestTvShows(@Path("page") page: Int = 1): MediaListResponse

    @GET("episodes/latest/page-{page}.json")
    suspend fun getLatestEpisodes(@Path("page") page: Int = 1): EpisodeListResponse

    @GET("imdb/api/?action=stats")
    suspend fun getStats(): StatsResponse
}
