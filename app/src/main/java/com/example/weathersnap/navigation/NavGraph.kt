package com.example.weathersnap.navigation


import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weathersnap.ui.camera.CameraScreen
import com.example.weathersnap.ui.report.CreateReportScreen
import com.example.weathersnap.ui.reports.ReportsScreen
import com.example.weathersnap.ui.weather.WeatherScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "weather"
    ) {
        composable("weather") {
            WeatherScreen(navController = navController)
        }

        composable("create_report") {
            CreateReportScreen(navController = navController)
        }

        composable("reports") {
            ReportsScreen(navController = navController)
        }
    }
}