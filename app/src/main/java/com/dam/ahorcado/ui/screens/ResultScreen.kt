package com.dam.ahorcado.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.PlayedWord

@Composable
fun ResultScreen(player: String, score: Int, gameViewModel: GameViewModel, onPlayAgain: () -> Unit) {
    val state by gameViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val shareText = stringResource(R.string.share_message, player, score)
    val shareTitle = stringResource(R.string.share_score)

    // El jugador y los puntos vienen de la ruta. Las palabras están en el mismo ViewModel que en Juego
    ResultContent(player, score, state.playedWords, onPlayAgain) {
        // Creo el Intent y Android abre el menú para elegir con qué app compartirlo
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, shareTitle))
    }
}

@Composable
private fun ResultContent(
    player: String,
    score: Int,
    words: List<PlayedWord>,
    onPlayAgain: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.game_result, player), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.score, score), style = MaterialTheme.typography.titleLarge)

        // La LazyColumn va pintando las filas que se ven mientras bajas por el resumen
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(words) { word ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(word.word, modifier = Modifier.weight(1f))
                        Text(stringResource(if (word.guessed) R.string.guessed else R.string.missed))
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPlayAgain, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.play_again))
            }
            Button(onClick = onShare, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.share_score))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultPreview() {
    AhorcadoTheme {
        ResultContent("Ana", 50, listOf(PlayedWord("GATO", true), PlayedWord("CABALLO", false)), {}, {})
    }
}
