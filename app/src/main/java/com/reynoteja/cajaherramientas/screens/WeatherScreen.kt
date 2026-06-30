package com.reynoteja.cajaherramientas.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Foggy
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.reynoteja.cajaherramientas.common.ErrorBox
import com.reynoteja.cajaherramientas.common.LoadingBox
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.WeatherResponse
import com.reynoteja.cajaherramientas.navigation.Screen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class WeatherInfo(val description: String, val icon: ImageVector)

private fun describe(code: Int?): WeatherInfo = when (code) {
    0 -> WeatherInfo("Despejado", Icons.Filled.WbSunny)
    1, 2 -> WeatherInfo("Parcialmente nublado", Icons.Filled.WbCloudy)
    3 -> WeatherInfo("Nublado", Icons.Filled.Cloud)
    45, 48 -> WeatherInfo("Neblina", Icons.Filled.Foggy)
    in 51..57 -> WeatherInfo("Llovizna", Icons.Filled.Grain)
    in 61..67 -> WeatherInfo("Lluvia", Icons.Filled.WaterDrop)
    in 71..77 -> WeatherInfo("Nieve", Icons.Filled.AcUnit)
    in 80..82 -> WeatherInfo("Chubascos", Icons.Filled.WaterDrop)
    in 95..99 -> WeatherInfo("Tormenta eléctrica", Icons.Filled.Thunderstorm)
    else -> WeatherInfo("Sin datos", Icons.Filled.Cloud)
}

@Composable
fun WeatherScreen(navController: NavController) {
    var state by remember { mutableStateOf<UiState<WeatherResponse>>(UiState.Loading) }

    LaunchedEffect(Unit) {
        state = try {
            UiState.Success(RetrofitClient.api.getWeather())
        } catch (e: Exception) {
            UiState.Error("No se pudo obtener el clima: ${e.message}")
        }
    }

    val today = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale("es")))
            .replaceFirstChar { it.uppercase() }
    }

    ToolScaffold(Screen.Weather.title, navController) { mod ->
        Column(
            modifier = mod.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Santo Domingo, República Dominicana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(today, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message)
                is UiState.Success -> {
                    val cw = s.data.currentWeather
                    val info = describe(cw?.weatherCode)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(info.icon, contentDescription = info.description, tint = Color.White, modifier = Modifier.size(110.dp))
                            Text("${cw?.temperature?.toInt() ?: "--"}°C", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(info.description, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Row {
                                Icon(Icons.Filled.Air, contentDescription = "Viento", tint = Color.White)
                                Text("  Viento: ${cw?.windspeed ?: "--"} km/h", color = Color.White)
                            }
                        }
                    }
                    Text("Datos: Open-Meteo (actualizado al momento de la consulta).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                else -> {}
            }
        }
    }
}
