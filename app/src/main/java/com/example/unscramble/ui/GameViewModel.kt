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

import androidx.lifecycle.ViewModel
import com.example.unscramble.data.NORMAL_ATTEMPTS
import com.example.unscramble.data.POINTS_PER_REMAINING_ATTEMPT
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.words.animalWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel internal constructor(private val words: Set<String>) : ViewModel() {
    constructor() : this(animalWords)

    // La palabra secreta se queda en el ViewModel. La pantalla solo recibe el estado público.
    private var currentWord = words.random()
    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun updateLetter(input: String) {
        _uiState.update { state ->
            if (state.isRoundOver) state
            else state.copy(letterInput = input, guessError = null)
        }
    }

    fun tryLetter() {
        _uiState.update { state ->
            // Pasar a mayúscula permite comparar igual 'a' y 'A'.
            val letter = state.letterInput.trim().singleOrNull()?.uppercaseChar()
            when {
                state.isRoundOver -> state
                letter == null || !letter.isLetter() ->
                    state.copy(guessError = GuessError.INVALID_LETTER)
                letter in state.usedLetters ->
                    state.copy(guessError = GuessError.REPEATED_LETTER)
                else -> applyLetter(state, letter)
            }
        }
    }

    fun resetRound() {
        // Empezar de nuevo elige una palabra al azar y recupera los seis intentos.
        currentWord = words.random()
        _uiState.value = initialState()
    }

    private fun initialState(): GameUiState {
        return GameUiState(hiddenWord = maskWord(emptySet()))
    }

    private fun applyLetter(state: GameUiState, letter: Char): GameUiState {
        // Solo una letra nueva que no esté en la palabra consume un intento.
        val usedLetters = state.usedLetters + letter
        val wrongGuesses = state.wrongGuesses + if (letter in currentWord) 0 else 1
        val hiddenWord = maskWord(usedLetters)
        val isWordGuessed = '_' !in hiddenWord
        val remainingAttempts = NORMAL_ATTEMPTS - wrongGuesses

        // Si pierde, se muestra la solución. Si acierta, los intentos que quedan dan puntos.
        val displayedWord = if (remainingAttempts == 0) currentWord.toList().joinToString(" ") else hiddenWord
        val score = if (isWordGuessed) SCORE_INCREASE + POINTS_PER_REMAINING_ATTEMPT * remainingAttempts else 0

        return state.copy(
            hiddenWord = displayedWord,
            letterInput = "",
            usedLetters = usedLetters,
            wrongGuesses = wrongGuesses,
            score = score,
            guessError = null,
            isWordGuessed = isWordGuessed
        )
    }

    private fun maskWord(usedLetters: Set<Char>): String {
        // Recorremos toda la palabra para destapar una letra en todas sus posiciones.
        return currentWord.map { letter ->
            if (letter in usedLetters) letter else '_'
        }.joinToString(" ")
    }
}
