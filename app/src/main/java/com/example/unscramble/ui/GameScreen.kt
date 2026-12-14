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

package com.example.unscramble.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unscramble.R
import com.example.unscramble.data.NORMAL_ATTEMPTS
import com.example.unscramble.ui.theme.UnscrambleTheme

@Composable
fun GameScreen(gameViewModel: GameViewModel = viewModel()) {
    // Recogemos el estado del ViewModel para que Compose actualice lo que se ve.
    val state by gameViewModel.uiState.collectAsState()
    GameContent(
        state = state,
        onLetterChange = { gameViewModel.updateLetter(it) },
        onTryLetter = { gameViewModel.tryLetter() },
        onRestart = { gameViewModel.resetRound() }
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    onRestart: () -> Unit
) {
    val padding = dimensionResource(R.dimen.padding_medium)

    // Los componentes reciben datos y eventos desde arriba. El scroll deja sitio al teclado.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(padding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.normal_round),
            style = MaterialTheme.typography.titleMedium
        )
        HangmanImage(wrongGuesses = state.wrongGuesses)

        Text(
            text = state.hiddenWord,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.remaining_attempts, state.remainingAttempts, NORMAL_ATTEMPTS),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = if (state.usedLetters.isEmpty()) {
                stringResource(R.string.no_used_letters)
            } else {
                stringResource(R.string.used_letters, state.usedLetters.joinToString(", "))
            },
            textAlign = TextAlign.Center
        )

        // Al terminar la ronda, el campo de juego deja paso al resultado y al botón de reinicio.
        if (state.isRoundOver) {
            val result = if (state.isWordGuessed) R.string.round_won else R.string.round_lost
            Text(stringResource(result), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.score, state.score))
            Button(onClick = onRestart) {
                Text(stringResource(R.string.play_again))
            }
        } else {
            LetterInput(
                value = state.letterInput,
                error = state.guessError,
                onValueChange = onLetterChange,
                onTryLetter = onTryLetter
            )
        }
    }
}

@Composable
private fun HangmanImage(wrongGuesses: Int) {
    // Cada fallo selecciona el PNG que corresponde. El cero muestra el dibujo inicial.
    val image = when (wrongGuesses) {
        0 -> R.drawable.ahorcado_0
        1 -> R.drawable.ahorcado_1
        2 -> R.drawable.ahorcado_2
        3 -> R.drawable.ahorcado_3
        4 -> R.drawable.ahorcado_4
        5 -> R.drawable.ahorcado_5
        else -> R.drawable.ahorcado_6
    }

    Card(
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = stringResource(R.string.hangman_description, wrongGuesses, NORMAL_ATTEMPTS),
            modifier = Modifier.fillMaxWidth().height(228.dp)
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
    val errorMessage = when (error) {
        GuessError.INVALID_LETTER -> R.string.invalid_letter
        GuessError.REPEATED_LETTER -> R.string.repeated_letter
        null -> null
    }

    // El botón y la acción del teclado envían el mismo evento al ViewModel.
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        singleLine = true,
        label = {
            Text(stringResource(R.string.enter_letter))
        },
        isError = errorMessage != null,
        supportingText = {
            if (errorMessage != null) Text(stringResource(errorMessage))
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onTryLetter() })
    )
    Button(onClick = onTryLetter) {
        Text(stringResource(R.string.submit))
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    // La vista previa usa datos de ejemplo y se puede ver sin arrancar el juego.
    UnscrambleTheme {
        GameContent(
            state = GameUiState(hiddenWord = "_ _ _ A", usedLetters = setOf('A', 'S'), wrongGuesses = 1),
            onLetterChange = {},
            onTryLetter = {},
            onRestart = {}
        )
    }
}
