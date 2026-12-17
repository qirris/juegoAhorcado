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

import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

// Esto es lo que necesita la pantalla para pintar la partida
data class GameUiState(
    val player: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val totalWords: Int = DEFAULT_WORDS_PER_GAME,
    val wordNumber: Int = 0,
    val hiddenWord: String = "",
    val letterInput: String = "",
    val usedLetters: Set<Char> = emptySet(),
    val wrongGuesses: Int = 0,
    val score: Int = 0,
    val guessError: GuessError? = null,
    val wordGuessed: Boolean? = null,
    val playedWords: List<PlayedWord> = emptyList()
) {
    val remainingAttempts: Int
        get() = difficulty.maxAttempts - wrongGuesses

    // Mientras wordGuessed sea null seguimos jugando esa palabra
    val isRoundOver: Boolean
        get() = wordGuessed != null

    val isGameOver: Boolean
        get() = isRoundOver && wordNumber == totalWords
}

data class PlayedWord(val word: String, val guessed: Boolean)

enum class GuessError {
    INVALID_LETTER,
    REPEATED_LETTER
}
