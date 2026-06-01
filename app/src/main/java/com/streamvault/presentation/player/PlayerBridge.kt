package com.streamvault.presentation.player

import android.util.Log
import android.webkit.JavascriptInterface

data class PlayerEventData(
    val imdb: String? = null,
    val tmdb: String? = null,
    val mediaType: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val title: String? = null,
    val poster: String? = null,
    val playerStatus: String? = null,
    val playerProgress: Double = 0.0,
    val playerDuration: Double = 0.0
)

class PlayerBridge(
    private val onEvent: (PlayerEventData) -> Unit
) {
    @JavascriptInterface
    fun onPlayerEvent(jsonData: String) {
        try {
            val gson = com.google.gson.Gson()
            val data = gson.fromJson(jsonData, PlayerEventData::class.java)
            onEvent(data)
        } catch (e: Exception) {
            Log.e("PlayerBridge", "Failed to parse player event", e)
        }
    }
}
