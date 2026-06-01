package com.streamvault.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamvault.data.repository.HistoryRepository
import com.streamvault.data.repository.MediaRepository
import com.streamvault.data.repository.PreferencesRepository
import com.streamvault.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class SettingsUiState(
    val darkMode: Int = Constants.DARK_MODE_SYSTEM,
    val subtitleLanguage: String = Constants.DEFAULT_SUBTITLE_LANG,
    val cacheSize: String = "Calculating...",
    val appVersion: String = "1.0.0"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val historyRepository: HistoryRepository,
    private val mediaRepository: MediaRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadPreferences()
        calculateCacheSize()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            val darkMode = preferencesRepository.darkMode.first()
            val subtitleLang = preferencesRepository.subtitleLanguage.first()
            _uiState.value = _uiState.value.copy(
                darkMode = darkMode,
                subtitleLanguage = subtitleLang
            )
        }
    }

    fun setDarkMode(mode: Int) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(mode)
            _uiState.value = _uiState.value.copy(darkMode = mode)
        }
    }

    fun setSubtitleLanguage(lang: String) {
        viewModelScope.launch {
            preferencesRepository.setSubtitleLanguage(lang)
            _uiState.value = _uiState.value.copy(subtitleLanguage = lang)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearAllHistory()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            try {
                val cacheDir = context.cacheDir
                cacheDir.deleteRecursively()
                mediaRepository.clearCache()
                calculateCacheSize()
            } catch (_: Exception) { }
        }
    }

    private fun calculateCacheSize() {
        viewModelScope.launch {
            try {
                val cacheDir = context.cacheDir
                val size = getDirSize(cacheDir)
                val sizeText = when {
                    size > 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024.0))
                    size > 1024 -> String.format("%.1f KB", size / 1024.0)
                    else -> "$size B"
                }
                _uiState.value = _uiState.value.copy(cacheSize = if (size == 0L) "0 B" else sizeText)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(cacheSize = "0 B")
            }
        }
    }

    private fun getDirSize(dir: File): Long {
        var size = 0L
        if (dir.isDirectory) {
            dir.listFiles()?.forEach { file ->
                size += if (file.isFile) file.length() else getDirSize(file)
            }
        }
        return size
    }
}
