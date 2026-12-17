package com.dam.ahorcado.ui.navigation

import android.net.Uri
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

internal object Routes {
    const val HOME = "inicio"
    const val SETTINGS = "ajustes"
    const val PLAYER = "jugador"
    const val CATEGORY = "categoria"
    const val DIFFICULTY = "dificultad"
    const val SCORE = "puntuacion"
    const val GAME = "juego/{$PLAYER}/{$CATEGORY}/{$DIFFICULTY}"
    const val RESULT = "resultado/{$PLAYER}/{$SCORE}"

    // Codifico el nombre para que los espacios y las barras no rompan la ruta
    fun game(player: String, category: Category, difficulty: Difficulty): String =
        "juego/${Uri.encode(player)}/${category.name}/${difficulty.name}"

    fun result(player: String, score: Int): String = "resultado/${Uri.encode(player)}/$score"
}
