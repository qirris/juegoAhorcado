/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.GuessError
import com.dam.ahorcado.viewmodel.SettingsUiState

@Composable
fun GameScreen(
    gameViewModel: GameViewModel,
    settings: SettingsUiState,
    onShowResult: (String, Int) -> Unit
) {
    // Cuando cambia el estado Compose actualiza lo que se ve en Juego
    val state by gameViewModel.uiState.collectAsState()
    if (state.wordNumber == 0) return
    GameContent(
        state = state,
        settings = settings,
        onLetterChange = gameViewModel::updateLetter,
        onTryLetter = gameViewModel::tryLetter,
        onHint = gameViewModel::useHint,
        onNextWord = gameViewModel::nextWord,
        onShowResult = { onShowResult(state.player, state.score) }
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    settings: SettingsUiState,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    onHint: () -> Unit,
    onNextWord: () -> Unit,
    onShowResult: () -> Unit
) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // En horizontal pongo el dibujo a un lado y en vertical encima de la palabra
    val controls: @Composable () -> Unit = {
        GameControls(state, settings, onLetterChange, onTryLetter, onHint, onNextWord, onShowResult)
    }
    val screen = Modifier.fillMaxSize().imePadding()
        .verticalScroll(rememberScrollState()).padding(16.dp)

    if (landscape) {
        Row(
            modifier = screen,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            HangmanImage(state, Modifier.weight(1f), height = 144.dp)
            Column(modifier = Modifier.weight(1f)) { controls() }
        }
    } else {
        Column(
            modifier = screen,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HangmanImage(state, Modifier.widthIn(max = 360.dp).fillMaxWidth())
            controls()
        }
    }
}

@Composable
private fun GameControls(
    state: GameUiState,
    settings: SettingsUiState,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    onHint: () -> Unit,
    onNextWord: () -> Unit,
    onShowResult: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.word_progress, state.wordNumber, state.totalWords),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            stringResource(R.string.player_difficulty, state.player, stringResource(state.difficulty.label)),
            textAlign = TextAlign.Center
        )
        if (settings.showCategory) {
            Text(stringResource(R.string.current_category, stringResource(state.category.label)))
        }
        Text(state.hiddenWord, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(stringResource(R.string.remaining_attempts, state.remainingAttempts, state.difficulty.maxAttempts))
        LinearProgressIndicator(
            progress = { state.remainingAttempts.toFloat() / state.difficulty.maxAttempts },
            modifier = Modifier.fillMaxWidth()
        )

        val letters = if (state.usedLetters.isEmpty()) {
            stringResource(R.string.no_used_letters)
        } else {
            stringResource(R.string.used_letters, state.usedLetters.joinToString(", "))
        }
        Text(letters, textAlign = TextAlign.Center)
        Text(stringResource(R.string.score, state.score))

        if (state.isRoundOver) {
            val result = if (state.wordGuessed == true) R.string.round_won else R.string.round_lost
            Text(stringResource(result), style = MaterialTheme.typography.titleMedium)
            if (state.isGameOver) {
                Button(onClick = onShowResult) { Text(stringResource(R.string.show_result)) }
            } else {
                Button(onClick = onNextWord) { Text(stringResource(R.string.next_word)) }
            }
        } else {
            LetterInput(state.letterInput, state.guessError, onLetterChange, onTryLetter)
            if (settings.hintsEnabled) {
                OutlinedButton(onClick = onHint) { Text(stringResource(R.string.use_hint)) }
            }
        }
    }
}

private val normalImages = listOf(
    R.drawable.ahorcado_0, R.drawable.ahorcado_1, R.drawable.ahorcado_2, R.drawable.ahorcado_3,
    R.drawable.ahorcado_4, R.drawable.ahorcado_5, R.drawable.ahorcado_6
)
private val easyImages = listOf(R.drawable.ahorcado_suelo, R.drawable.ahorcado_poste) + normalImages
private val hardImages = listOf(
    R.drawable.ahorcado_0, R.drawable.ahorcado_2, R.drawable.ahorcado_4,
    R.drawable.ahorcado_5, R.drawable.ahorcado_6
)

@Composable
private fun HangmanImage(
    state: GameUiState,
    modifier: Modifier = Modifier,
    height: Dp = 192.dp
) {
    // Cada fallo elige el dibujo que toca según los intentos de esa dificultad
    val images = when (state.difficulty) {
        Difficulty.FACIL -> easyImages
        Difficulty.NORMAL -> normalImages
        Difficulty.DIFICIL -> hardImages
    }

    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Image(
            painter = painterResource(images[state.wrongGuesses]),
            contentDescription = stringResource(
                R.string.hangman_description,
                state.wrongGuesses,
                state.difficulty.maxAttempts
            ),
            modifier = Modifier.fillMaxWidth().height(height)
        )
    }
}

@Composable
private fun LetterInput(
    value: String,
    error: GuessError?,
    onValueChange: (String) -> Unit,
    onTryLetter: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onTryLetter()
    }
    val errorMessage = when (error) {
        GuessError.INVALID_LETTER -> R.string.invalid_letter
        GuessError.REPEATED_LETTER -> R.string.repeated_letter
        null -> null
    }

    // Desde el teclado se hace lo mismo que cuando pulso Probar
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        label = { Text(stringResource(R.string.enter_letter)) },
        singleLine = true,
        isError = errorMessage != null,
        supportingText = {
            if (errorMessage != null) Text(stringResource(errorMessage))
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { submit() })
    )
    Button(onClick = submit) { Text(stringResource(R.string.submit)) }
}

@Preview(showBackground = true)
@Composable
private fun GamePreview() {
    AhorcadoTheme {
        GameContent(
            state = GameUiState(player = "Ana", wordNumber = 1, hiddenWord = "_ A _ _", wrongGuesses = 2),
            settings = SettingsUiState(),
            onLetterChange = {},
            onTryLetter = {},
            onHint = {},
            onNextWord = {},
            onShowResult = {}
        )
    }
}
