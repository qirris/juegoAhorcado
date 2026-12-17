package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.DEFAULT_DARK_THEME
import com.dam.ahorcado.data.DEFAULT_HINTS_ENABLED
import com.dam.ahorcado.data.DEFAULT_SHOW_CATEGORY
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val darkTheme: Boolean = DEFAULT_DARK_THEME,
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,
    val hintsEnabled: Boolean = DEFAULT_HINTS_ENABLED,
    val showCategory: Boolean = DEFAULT_SHOW_CATEGORY
)

class SettingsViewModel : ViewModel() {
    // Dejo los ajustes aquí para usarlos también al volver a Juego
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(darkTheme = enabled) }
    }

    fun setWordsPerGame(number: Int) {
        _uiState.update { it.copy(wordsPerGame = number) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hintsEnabled = enabled) }
    }

    fun setShowCategory(show: Boolean) {
        _uiState.update { it.copy(showCategory = show) }
    }
}
