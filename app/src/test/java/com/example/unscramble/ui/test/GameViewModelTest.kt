/*
 * Copyright (c)2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.unscramble.ui.test

import com.example.unscramble.ui.GameViewModel
import com.example.unscramble.ui.GuessError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {
    // En las pruebas fijamos una palabra para poder comprobar qué letras se descubren.
    private val viewModel = GameViewModel(setOf("LLAMA"))

    @Test
    fun startsWithSixAttemptsAndAHiddenWord() {
        val state = viewModel.uiState.value
        assertEquals("_ _ _ _ _", state.hiddenWord)
        assertEquals(6, state.remainingAttempts)
        assertTrue(state.usedLetters.isEmpty())
        assertFalse(state.isRoundOver)
    }

    @Test
    fun revealsAllOccurrencesOfALetter() {
        submit("a")
        val state = viewModel.uiState.value
        assertEquals("_ _ A _ A", state.hiddenWord)
        assertEquals(6, state.remainingAttempts)
        assertEquals(setOf('A'), state.usedLetters)
    }

    @Test
    fun repeatedLetterDoesNotTakeAnotherAttempt() {
        submit("s")
        assertEquals(5, viewModel.uiState.value.remainingAttempts)

        submit("S")
        val state = viewModel.uiState.value
        assertEquals(5, state.remainingAttempts)
        assertEquals(setOf('S'), state.usedLetters)
        assertEquals(GuessError.REPEATED_LETTER, state.guessError)
    }

    @Test
    fun wrongInputDoesNotChangeTheRound() {
        submit("12")
        val state = viewModel.uiState.value
        assertEquals(GuessError.INVALID_LETTER, state.guessError)
        assertEquals(6, state.remainingAttempts)
        assertTrue(state.usedLetters.isEmpty())
    }

    @Test
    fun sixMissesRevealTheWordAndEndTheRound() {
        for (letter in "BCDEFG") {
            submit(letter.toString())
        }

        val state = viewModel.uiState.value
        assertTrue(state.isRoundOver)
        assertFalse(state.isWordGuessed)
        assertEquals(0, state.remainingAttempts)
        assertEquals("L L A M A", state.hiddenWord)
        assertEquals(0, state.score)

        submit("L")
        assertEquals(state, viewModel.uiState.value)
    }

    @Test
    fun solvingTheWordAddsPointsAndRestartResetsTheRound() {
        for (letter in "SLAM") {
            submit(letter.toString())
        }

        val won = viewModel.uiState.value
        assertTrue(won.isWordGuessed)
        assertTrue(won.isRoundOver)
        assertEquals(45, won.score)

        viewModel.resetRound()
        val reset = viewModel.uiState.value
        assertEquals("_ _ _ _ _", reset.hiddenWord)
        assertEquals(6, reset.remainingAttempts)
        assertEquals(0, reset.score)
        assertNull(reset.guessError)
        assertFalse(reset.isRoundOver)
    }

    private fun submit(letter: String) {
        viewModel.updateLetter(letter)
        viewModel.tryLetter()
    }
}
