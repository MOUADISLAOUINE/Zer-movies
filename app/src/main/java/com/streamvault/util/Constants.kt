package com.streamvault.util

object Constants {
    const val BASE_URL = "https://vidapi.ru/"
    const val PLAYER_BASE_URL = "https://vaplayer.ru/embed/"
    const val PRIMARY_COLOR = "%23E50914"
    const val DEFAULT_SUBTITLE_LANG = "fr"
    const val PAGE_SIZE = 24

    // DataStore keys
    const val PREFS_NAME = "streamvault_prefs"
    const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    const val KEY_DARK_MODE = "dark_mode"
    const val KEY_SUBTITLE_LANG = "subtitle_lang"
    const val KEY_LAST_WATCHED = "last_watched_"

    // Dark mode values
    const val DARK_MODE_SYSTEM = 0
    const val DARK_MODE_ON = 1
    const val DARK_MODE_OFF = 2
}
