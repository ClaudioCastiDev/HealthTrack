package com.example.healthtrack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.healthtrack.ui.screens.*

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        
        composable(Screen.WaterIntake.route) {
            WaterIntakeScreen(navController = navController)
        }
        
        composable(Screen.MealRecord.route) {
            MealRecordScreen(navController = navController)
        }
        
        composable(Screen.Exercise.route) {
            ExerciseScreen(navController = navController)
        }
        
        composable(Screen.History.route) {
            HistoryScreen(navController = navController)
        }
        
        composable(Screen.Summary.route) {
            SummaryScreen(navController = navController)
        }
    }
}
