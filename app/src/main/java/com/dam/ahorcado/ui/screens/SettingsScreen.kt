package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import com.dam.ahorcado.data.LONG_GAME_WORDS
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    // La pantalla lee los ajustes y le avisa al ViewModel cuando cambio una opción
    val settings by settingsViewModel.uiState.collectAsState()
    SettingsContent(
        settings = settings,
        onDarkThemeChange = settingsViewModel::setDarkTheme,
        onWordsChange = settingsViewModel::setWordsPerGame,
        onHintsChange = settingsViewModel::setHintsEnabled,
        onCategoryChange = settingsViewModel::setShowCategory
    )
}

@Composable
private fun SettingsContent(
    settings: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    onCategoryChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingSwitch(stringResource(R.string.dark_theme), settings.darkTheme, onDarkThemeChange)
        SettingSwitch(stringResource(R.string.enable_hints), settings.hintsEnabled, onHintsChange)

        Row(
            modifier = Modifier.fillMaxWidth().clickable { onCategoryChange(!settings.showCategory) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = settings.showCategory, onCheckedChange = onCategoryChange)
            Text(stringResource(R.string.show_category))
        }

        Column {
            Text(stringResource(R.string.words_per_game), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.words_next_game), style = MaterialTheme.typography.bodyMedium)
            for (number in listOf(DEFAULT_WORDS_PER_GAME, LONG_GAME_WORDS)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onWordsChange(number) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = settings.wordsPerGame == number,
                        onClick = { onWordsChange(number) }
                    )
                    Text(stringResource(R.string.words_option, number))
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        SettingsContent(SettingsUiState(darkTheme = true), {}, {}, {}, {})
    }
}
