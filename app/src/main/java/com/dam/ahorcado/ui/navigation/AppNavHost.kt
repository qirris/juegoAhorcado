package com.dam.ahorcado.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    gameViewModel: GameViewModel,
    settingsViewModel: SettingsViewModel,
    settings: SettingsUiState
) {
    val navController = rememberNavController()
    val destination by navController.currentBackStackEntryAsState()
    val currentRoute = destination?.destination?.route
    var showAbandon by rememberSaveable { mutableStateOf(false) }
    val inSettings = currentRoute == Routes.SETTINGS

    val returnHome: () -> Unit = {
        gameViewModel.resetGame()
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    BackHandler(enabled = currentRoute == Routes.GAME) {
        showAbandon = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (inSettings) R.string.settings else R.string.app_name)) },
                actions = {
                    if (currentRoute == Routes.GAME) {
                        TextButton(onClick = { showAbandon = true }) {
                            Text(stringResource(R.string.abandon))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !inSettings,
                    // Si estoy en Ajustes vuelvo a la pantalla de Juego que tenía abierta
                    onClick = { if (inSettings) navController.popBackStack() },
                    icon = { Icon(painterResource(R.drawable.ic_play), contentDescription = null) },
                    label = { Text(stringResource(R.string.play_tab)) }
                )
                NavigationBarItem(
                    selected = inSettings,
                    onClick = { if (!inSettings) navController.navigate(Routes.SETTINGS) },
                    icon = { Icon(painterResource(R.drawable.ic_settings), contentDescription = null) },
                    label = { Text(stringResource(R.string.settings)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen { player, category, difficulty ->
                    if (navController.currentDestination?.route == Routes.HOME) {
                        gameViewModel.resetGame()
                        navController.navigate(Routes.game(player, category, difficulty)) {
                            launchSingleTop = true
                        }
                    }
                }
            }

            composable(
                route = Routes.GAME,
                arguments = listOf(
                    navArgument(Routes.PLAYER) { type = NavType.StringType },
                    navArgument(Routes.CATEGORY) { type = NavType.StringType },
                    navArgument(Routes.DIFFICULTY) { type = NavType.StringType }
                )
            ) { entry ->
                val arguments = requireNotNull(entry.arguments)
                val player = requireNotNull(arguments.getString(Routes.PLAYER))
                val category = Category.valueOf(requireNotNull(arguments.getString(Routes.CATEGORY)))
                val difficulty = Difficulty.valueOf(requireNotNull(arguments.getString(Routes.DIFFICULTY)))

                // Cojo los datos de la ruta para preparar la partida la primera vez
                LaunchedEffect(player, category, difficulty) {
                    gameViewModel.startGame(player, category, difficulty, settings.wordsPerGame)
                }

                GameScreen(gameViewModel, settings) { name, score ->
                    navController.navigate(Routes.result(name, score)) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                }
            }

            composable(
                route = Routes.RESULT,
                arguments = listOf(
                    navArgument(Routes.PLAYER) { type = NavType.StringType },
                    navArgument(Routes.SCORE) { type = NavType.IntType }
                )
            ) { entry ->
                val arguments = requireNotNull(entry.arguments)
                ResultScreen(
                    player = requireNotNull(arguments.getString(Routes.PLAYER)),
                    score = arguments.getInt(Routes.SCORE),
                    gameViewModel = gameViewModel,
                    onPlayAgain = returnHome
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(settingsViewModel)
            }
        }
    }

    if (showAbandon && currentRoute == Routes.GAME) {
        AlertDialog(
            onDismissRequest = { showAbandon = false },
            title = { Text(stringResource(R.string.abandon_question)) },
            text = { Text(stringResource(R.string.abandon_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showAbandon = false
                    returnHome()
                }) {
                    Text(stringResource(R.string.abandon))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandon = false }) {
                    Text(stringResource(R.string.keep_playing))
                }
            }
        )
    }
}
