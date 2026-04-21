package com.example.mafia.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.mafia.ui.game.*
import com.example.mafia.domain.model.GamePhase
import androidx.compose.ui.Modifier
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable object SetupRoute
@Serializable object RevealRoute
@Serializable object NightRoute
@Serializable object DayRoute
@Serializable object VotingRoute
@Serializable object GameOverRoute

@Composable
fun MafiaNavGraph(
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = viewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsState()

    NavHost(
        navController = navController,
        startDestination = SetupRoute,
        modifier = modifier,
        enterTransition = { fadeIn() + slideInHorizontally { it } },
        exitTransition = { fadeOut() + slideOutHorizontally { -it } },
        popEnterTransition = { fadeIn() + slideInHorizontally { -it } },
        popExitTransition = { fadeOut() + slideOutHorizontally { it } }
    ) {
        composable<SetupRoute> {
            SetupScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
        composable<RevealRoute> {
            RoleRevealScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
        composable<NightRoute> {
            NightPhaseScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
        composable<DayRoute> {
            DaySummaryScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
        composable<VotingRoute> {
            VotingScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
        composable<GameOverRoute> {
            GameOverScreen(
                state = state,
                onIntent = viewModel::onIntent
            )
        }
    }
    
    // Auto-navigation based on phase
    androidx.compose.runtime.LaunchedEffect(state.phase) {
        val targetRoute: Any = when (state.phase) {
            GamePhase.SETUP -> SetupRoute
            GamePhase.REVEAL -> RevealRoute
            GamePhase.NIGHT -> NightRoute
            GamePhase.NIGHT_RESULT -> DayRoute
            GamePhase.DAY -> DayRoute
            GamePhase.VOTING -> VotingRoute
            GamePhase.GAMEOVER -> GameOverRoute
        }
        
        val alreadyThere = when(targetRoute) {
            is SetupRoute -> navController.currentDestination?.hasRoute<SetupRoute>() == true
            is RevealRoute -> navController.currentDestination?.hasRoute<RevealRoute>() == true
            is NightRoute -> navController.currentDestination?.hasRoute<NightRoute>() == true
            is DayRoute -> navController.currentDestination?.hasRoute<DayRoute>() == true
            is VotingRoute -> navController.currentDestination?.hasRoute<VotingRoute>() == true
            is GameOverRoute -> navController.currentDestination?.hasRoute<GameOverRoute>() == true
            else -> false
        }

        if (!alreadyThere) {
            navController.navigate(targetRoute) {
                launchSingleTop = true
                if (targetRoute is SetupRoute) {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            }
        }
    }
}
