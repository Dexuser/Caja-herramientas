package com.reynoteja.cajaherramientas.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.reynoteja.cajaherramientas.screens.AboutScreen
import com.reynoteja.cajaherramientas.screens.AgeScreen
import com.reynoteja.cajaherramientas.screens.GenderScreen
import com.reynoteja.cajaherramientas.screens.HomeScreen
import com.reynoteja.cajaherramientas.screens.NewsScreen
import com.reynoteja.cajaherramientas.screens.PokemonScreen
import com.reynoteja.cajaherramientas.screens.UniversitiesScreen
import com.reynoteja.cajaherramientas.screens.WeatherScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Gender.route) { GenderScreen(navController) }
        composable(Screen.Age.route) { AgeScreen(navController) }
        composable(Screen.Universities.route) { UniversitiesScreen(navController) }
        composable(Screen.Weather.route) { WeatherScreen(navController) }
        composable(Screen.Pokemon.route) { PokemonScreen(navController) }
        composable(Screen.News.route) { NewsScreen(navController) }
        composable(Screen.About.route) { AboutScreen(navController) }
    }
}
