package com.reynoteja.cajaherramientas.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.GenderResponse
import com.reynoteja.cajaherramientas.navigation.Screen
import kotlinx.coroutines.launch

@Composable
fun GenderScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var state by remember { mutableStateOf<UiState<GenderResponse>>(UiState.Idle) }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current

    val gender = (state as? UiState.Success)?.data?.gender
    val bgColor by animateColorAsState(
        targetValue = when (gender) {
            "male" -> Color(0xFF1976D2)   // Azul
            "female" -> Color(0xFFE91E8C) // Rosa
            else -> MaterialTheme.colorScheme.background
        },
        label = "bg"
    )

    fun search() {
        if (name.isBlank()) return
        keyboard?.hide()
        state = UiState.Loading
        scope.launch {
            state = try {
                UiState.Success(RetrofitClient.api.getGender(name.trim()))
            } catch (e: Exception) {
                UiState.Error("No se pudo predecir el género: ${e.message}")
            }
        }
    }

    ToolScaffold(Screen.Gender.title, navController, containerColor = bgColor) { mod ->
        Column(
            modifier = mod.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val onColor = if (gender == null) MaterialTheme.colorScheme.onBackground else Color.White

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la persona") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() })
            )
            Button(onClick = ::search, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("  Predecir género")
            }

            when (val s = state) {
                is UiState.Loading -> Text("Cargando...", color = onColor)
                is UiState.Error -> Text(s.message, color = Color.White, textAlign = TextAlign.Center)
                is UiState.Success -> {
                    val data = s.data
                    val icon = when (data.gender) {
                        "male" -> Icons.Filled.Male
                        "female" -> Icons.Filled.Female
                        else -> Icons.Filled.QuestionMark
                    }
                    Icon(icon, contentDescription = data.gender, tint = Color.White, modifier = Modifier.size(120.dp))
                    Text(
                        text = when (data.gender) {
                            "male" -> "Masculino"
                            "female" -> "Femenino"
                            else -> "Indeterminado"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    data.probability?.let {
                        Text("Probabilidad: ${(it * 100).toInt()}%", color = Color.White)
                    }
                    Text("Basado en ${data.count ?: 0} registros", color = Color.White)
                }
                else -> Text("Escribe un nombre y presiona Predecir.", color = onColor)
            }
        }
    }
}
