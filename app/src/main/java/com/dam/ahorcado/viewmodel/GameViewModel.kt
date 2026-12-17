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

package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.POINTS_PER_REMAINING_ATTEMPT
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel internal constructor(
    private val wordsForCategory: (Category) -> Set<String>
) : ViewModel() {
    constructor() : this({ category ->
        when (category) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }
    })

    // Aquí guardo la palabra real. La pantalla recibe la palabra con los huecos
    private var currentWord = ""
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun startGame(player: String, category: Category, difficulty: Difficulty, totalWords: Int) {
        // Si volvemos de Ajustes o giramos el móvil seguimos en la misma partida
        if (_uiState.value.wordNumber != 0) return

        currentWord = wordsForCategory(category).random()
        _uiState.value = GameUiState(
            player = player,
            category = category,
            difficulty = difficulty,
            totalWords = totalWords,
            wordNumber = 1,
            hiddenWord = maskWord(emptySet())
        )
    }

    fun nextWord() {
        val state = _uiState.value
        if (!state.isRoundOver || state.isGameOver) return

        // Quito las que ya han salido antes de elegir la siguiente
        val usedWords = state.playedWords.map { it.word }.toSet()
        currentWord = (wordsForCategory(state.category) - usedWords).random()
        _uiState.value = state.copy(
            wordNumber = state.wordNumber + 1,
            hiddenWord = maskWord(emptySet()),
            letterInput = "",
            usedLetters = emptySet(),
            wrongGuesses = 0,
            guessError = null,
            wordGuessed = null
        )
    }

    fun resetGame() {
        currentWord = ""
        _uiState.value = GameUiState()
    }

    fun updateLetter(input: String) {
        _uiState.update { state ->
            if (state.wordNumber == 0 || state.isRoundOver) state
            else state.copy(letterInput = input, guessError = null)
        }
    }

    fun tryLetter() {
        _uiState.update { state ->
            val letter = state.letterInput.trim().singleOrNull()?.let { normalizeLetter(it) }
            when {
                state.wordNumber == 0 || state.isRoundOver -> state
                letter == null || !letter.isLetter() ->
                    state.copy(guessError = GuessError.INVALID_LETTER)
                letter in state.usedLetters ->
                    state.copy(guessError = GuessError.REPEATED_LETTER)
                else -> applyLetter(state, letter, costsAttempt = letter !in normalizedWord())
            }
        }
    }

    fun useHint() {
        _uiState.update { state ->
            if (state.wordNumber == 0 || state.isRoundOver) return@update state

            // Busco una letra que todavía esté tapada y le quito un intento
            val letter = normalizedWord().first { it.isLetter() && it !in state.usedLetters }
            applyLetter(state, letter, costsAttempt = true)
        }
    }

    private fun applyLetter(state: GameUiState, letter: Char, costsAttempt: Boolean): GameUiState {
        val usedLetters = state.usedLetters + letter
        val wrongGuesses = state.wrongGuesses + if (costsAttempt) 1 else 0
        val remaining = state.difficulty.maxAttempts - wrongGuesses
        val maskedWord = maskWord(usedLetters)
        val guessed = when {
            remaining == 0 -> false
            '_' !in maskedWord -> true
            else -> null
        }

        // Al acabar la palabra la guardo para el resumen y sumo los puntos si se ha acertado
        val points = if (guessed == true) {
            SCORE_INCREASE + POINTS_PER_REMAINING_ATTEMPT * remaining
        } else {
            0
        }
        val playedWords = if (guessed != null) {
            state.playedWords + PlayedWord(currentWord, guessed)
        } else {
            state.playedWords
        }

        return state.copy(
            hiddenWord = if (guessed == false) currentWord.toList().joinToString(" ") else maskedWord,
            letterInput = "",
            usedLetters = usedLetters,
            wrongGuesses = wrongGuesses,
            score = state.score + points,
            guessError = null,
            wordGuessed = guessed,
            playedWords = playedWords
        )
    }

    private fun maskWord(usedLetters: Set<Char>): String {
        // Recorro toda la palabra para destapar la letra en todos los sitios donde salga
        return currentWord.map { letter ->
            if (!letter.isLetter() || normalizeLetter(letter) in usedLetters) letter else '_'
        }.joinToString(" ")
    }

    private fun normalizedWord(): List<Char> = currentWord.map { normalizeLetter(it) }

    private fun normalizeLetter(letter: Char): Char {
        // Por ejemplo una A sirve para destapar una Á. La Ñ cuenta como su propia letra
        return when (val upper = letter.uppercaseChar()) {
            'Á' -> 'A'
            'É' -> 'E'
            'Í' -> 'I'
            'Ó' -> 'O'
            'Ú', 'Ü' -> 'U'
            else -> upper
        }
    }
}
