package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme

@Composable
fun HomeScreen(onStartGame: (String, Category, Difficulty) -> Unit) {
    // Así siguen puestos el nombre y las opciones si giro el móvil
    var player by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    var nameError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = player,
            onValueChange = {
                player = it
                nameError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.player_name)) },
            singleLine = true,
            isError = nameError,
            supportingText = {
                if (nameError) Text(stringResource(R.string.name_required))
            }
        )
        CategoryPicker(category = category, onCategoryChange = { category = it })
        DifficultyPicker(difficulty = difficulty, onDifficultyChange = { difficulty = it })

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                // Si dejó el nombre vacío marco el campo. Si lo puso ya podemos jugar
                nameError = player.isBlank()
                if (!nameError) onStartGame(player.trim(), category, difficulty)
            }
        ) {
            Text(stringResource(R.string.start_game))
        }
    }
}

@Composable
private fun CategoryPicker(category: Category, onCategoryChange: (Category) -> Unit) {
    Column {
        Text(stringResource(R.string.category), style = MaterialTheme.typography.titleMedium)
        for (option in Category.entries) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onCategoryChange(option) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == category, onClick = { onCategoryChange(option) })
                Text(stringResource(option.label))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DifficultyPicker(difficulty: Difficulty, onDifficultyChange: (Difficulty) -> Unit) {
    // remember guarda si está abierto este menú mientras se dibuja la pantalla
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = stringResource(difficulty.label),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.difficulty)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )

        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (option in Difficulty.entries) {
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(
                                R.string.difficulty_option,
                                stringResource(option.label),
                                option.maxAttempts
                            )
                        )
                    },
                    onClick = {
                        onDifficultyChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    AhorcadoTheme(darkTheme = false) { HomeScreen { _, _, _ -> } }
}
