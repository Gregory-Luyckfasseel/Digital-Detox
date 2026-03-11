package com.prog7313.digitaldetox.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.prog7313.digitaldetox.screens.EditScreen
import com.prog7313.digitaldetox.screens.HistoryScreen
import com.prog7313.digitaldetox.screens.HomeScreen
import com.prog7313.digitaldetox.viewmodel.DetoxViewModel

@Composable
fun AppNavGraph(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetoxViewModel = viewModel(factory = DetoxViewModel.Factory(LocalContext.current))
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        // Home Screen
        composable(Routes.HOME) {
            HomeScreen(
                uiState = uiState,
                onStartSessionClick = { category ->
                    viewModel.startSession(category)
                },
                onEndSessionClick = {
                    viewModel.endSession()
                },
                onHistoryClick = {
                    navController.navigate(Routes.HISTORY)
                },
                onExit = onExit
            )
        }

        // History Screen
        composable(Routes.HISTORY) {
            HistoryScreen(
                uiState = uiState,
                onSessionClick = { session ->
                    navController.navigate("${Routes.EDIT}/${session.id}")
                },
                onDeleteSession = { session ->
                    viewModel.deleteSession(session)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Edit/Note Screen
        composable(
            route = "${Routes.EDIT}/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: -1L
            val session = uiState.sessions.find { it.id == sessionId }

            if (session != null) {
                EditScreen(
                    session = session,
                    onSaveClick = { updatedSession ->
                        viewModel.updateSession(updatedSession)
                        navController.popBackStack()
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
