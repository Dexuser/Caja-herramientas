package com.reynoteja.cajaherramientas.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Caja de Herramientas")
    data object Gender : Screen("gender", "Predecir Género")
    data object Age : Screen("age", "Predecir Edad")
    data object Universities : Screen("universities", "Universidades")
    data object Weather : Screen("weather", "Clima en RD")
    data object Pokemon : Screen("pokemon", "Pokémon")
    data object News : Screen("news", "Noticias WordPress")
    data object About : Screen("about", "Acerca de")
}
