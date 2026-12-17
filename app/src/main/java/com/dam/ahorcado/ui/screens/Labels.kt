package com.dam.ahorcado.ui.screens

import androidx.annotation.StringRes
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

@get:StringRes
internal val Category.label: Int
    get() = when (this) {
        Category.ANIMALES -> R.string.animals
        Category.INFORMATICA -> R.string.computing
        Category.DEPORTES -> R.string.sports
    }

@get:StringRes
internal val Difficulty.label: Int
    get() = when (this) {
        Difficulty.FACIL -> R.string.easy
        Difficulty.NORMAL -> R.string.normal
        Difficulty.DIFICIL -> R.string.hard
    }
