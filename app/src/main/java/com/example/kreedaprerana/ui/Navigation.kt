package com.example.kreedaprerana.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.kreedaprerana.ui.screens.*
import com.example.kreedaprerana.viewmodel.AthleteViewModel
import com.example.kreedaprerana.viewmodel.AuthState
import com.example.kreedaprerana.viewmodel.AuthViewModel
import com.example.kreedaprerana.viewmodel.StopwatchViewModel
import com.example.kreedaprerana.viewmodel.TalentPredictionViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Login : Screen("login", "Login", Icons.Filled.Lock)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Athletes : Screen("athletes", "Athletes", Icons.Filled.Groups)
    object Leaderboard : Screen("leaderboard", "Leaderboard", Icons.Filled.Leaderboard)
    object AddAthlete : Screen("add_athlete", "Add Athlete", Icons.Filled.PersonAdd)
    object BatchEntry : Screen("batch_entry", "Batch Entry", Icons.Filled.List)
    object TalentPredictor : Screen("talent_predictor", "Predictor", Icons.Filled.Insights)
    object Stopwatch : Screen("stopwatch?athleteId={athleteId}", "Stopwatch", Icons.Filled.Timer) {
        fun createRoute(athleteId: Int? = null) = if (athleteId != null) "stopwatch?athleteId=$athleteId" else "stopwatch"
    }
    object Graph : Screen("graph/{athleteId}", "Talent Curve", Icons.Filled.SsidChart) {
        fun createRoute(athleteId: Int) = "graph/$athleteId"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    athleteViewModel: AthleteViewModel,
    stopwatchViewModel: StopwatchViewModel,
    authViewModel: AuthViewModel,
    talentPredictionViewModel: TalentPredictionViewModel
) {
    val bottomNavItems = listOf(Screen.Dashboard, Screen.Athletes, Screen.Leaderboard)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")?.substringBefore("/")
    
    val authState by authViewModel.authState.collectAsState()

    Scaffold(
        bottomBar = {
            if (bottomNavItems.any { currentRoute == it.route } && authState is AuthState.Authenticated) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color(0xFF4DD0E1).copy(alpha = 0.3f),
                                selectedIconColor = Color(0xFF006064),
                                selectedTextColor = Color(0xFF006064)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (authState is AuthState.Authenticated) Screen.Dashboard.route else Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToMain = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    athleteViewModel = athleteViewModel,
                    onNavigateToStopwatch = { navController.navigate(Screen.Stopwatch.createRoute()) },
                    onNavigateToBatchEntry = { navController.navigate(Screen.BatchEntry.route) },
                    onNavigateToAddAthlete = { navController.navigate(Screen.AddAthlete.route) },
                    onNavigateToAthletes = { navController.navigate(Screen.Athletes.route) },
                    onNavigateToPredictor = { navController.navigate(Screen.TalentPredictor.route) }
                )
            }
            composable(Screen.Athletes.route) {
                AthleteScreen(
                    viewModel = athleteViewModel,
                    onNavigateToAddAthlete = { navController.navigate(Screen.AddAthlete.route) },
                    onNavigateToGraph = { id -> navController.navigate(Screen.Graph.createRoute(id)) }
                )
            }
            composable(Screen.AddAthlete.route) {
                AddAthleteScreen(
                    viewModel = athleteViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Leaderboard.route) {
                LeaderboardScreen(viewModel = athleteViewModel)
            }
            composable(Screen.BatchEntry.route) {
                BatchEntryScreen(viewModel = athleteViewModel)
            }
            composable(Screen.TalentPredictor.route) {
                TalentPredictionScreen(viewModel = talentPredictionViewModel)
            }
            composable(
                route = Screen.Stopwatch.route,
                arguments = listOf(navArgument("athleteId") { 
                    type = NavType.IntType 
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val athleteIdArg = backStackEntry.arguments?.getInt("athleteId") ?: -1
                val initialAthleteId = if (athleteIdArg != -1) athleteIdArg else null
                
                StopwatchScreen(
                    initialAthleteId = initialAthleteId,
                    stopwatchViewModel = stopwatchViewModel,
                    athleteViewModel = athleteViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onTrialSaved = { savedAthleteId ->
                        navController.popBackStack()
                        navController.navigate(Screen.Graph.createRoute(savedAthleteId))
                    }
                )
            }
            composable(
                route = Screen.Graph.route,
                arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
            ) { backStackEntry ->
                val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
                GraphScreen(
                    athleteId = athleteId, 
                    viewModel = athleteViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
