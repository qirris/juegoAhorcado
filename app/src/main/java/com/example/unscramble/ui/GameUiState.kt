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

import com.example.unscramble.data.NORMAL_ATTEMPTS

// La pantalla recibe una copia de estos datos cada vez que cambia la ronda.
data class GameUiState(
    val hiddenWord: String = "",
    val letterInput: String = "",
    val usedLetters: Set<Char> = emptySet(),
    val wrongGuesses: Int = 0,
    val score: Int = 0,
    val guessError: GuessError? = null,
    val isWordGuessed: Boolean = false
) {
    val remainingAttempts: Int
        get() = NORMAL_ATTEMPTS - wrongGuesses

    val isRoundOver: Boolean
        get() = isWordGuessed || remainingAttempts == 0
}

// El ViewModel indica el tipo de error y la pantalla muestra su texto.
enum class GuessError {
    INVALID_LETTER,
    REPEATED_LETTER
}
