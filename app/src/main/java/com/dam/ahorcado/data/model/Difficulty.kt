package com.dam.ahorcado.data.model

// Aquí pongo cuántos intentos tiene cada dificultad
enum class Difficulty(val maxAttempts: Int) {
    FACIL(8),
    NORMAL(6),
    DIFICIL(4)
}
