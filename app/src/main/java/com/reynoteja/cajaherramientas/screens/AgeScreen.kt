package com.reynoteja.cajaherramientas.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Elderly
import androidx.compose.material.icons.filled.EmojiPeople
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.reynoteja.cajaherramientas.common.ErrorBox
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.AgeResponse
import com.reynoteja.cajaherramientas.navigation.Screen
import kotlinx.coroutines.launch

private data class AgeStage(val label: String, val icon: ImageVector, val color: Color, val message: String)

private fun stageFor(age: Int): AgeStage = when {
    age < 30 -> AgeStage("Joven", Icons.Filled.EmojiPeople, Color(0xFF43A047), "¡Está en plena juventud!")
    age < 60 -> AgeStage("Adulto", Icons.Filled.Man, Color(0xFF1E88E5), "Es una persona adulta.")
    else -> AgeStage("Anciano", Icons.Filled.Elderly, Color(0xFF8E24AA), "Es una persona de la tercera edad.")
}

@Composable
fun AgeScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var state by remember { mutableStateOf<UiState<AgeResponse>>(UiState.Idle) }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current

    fun search() {
        if (name.isBlank()) return
        keyboard?.hide()
        state = UiState.Loading
        scope.launch {
            state = try {
                UiState.Success(RetrofitClient.api.getAge(name.trim()))
            } catch (e: Exception) {
                UiState.Error("No se pudo obtener la edad: ${e.message}")
            }
        }
    }

    ToolScaffold(Screen.Age.title, navController) { mod ->
        Column(
            modifier = mod.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la persona") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() })
            )
            Button(onClick = ::search, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("  Calcular edad")
            }

            when (val s = state) {
                is UiState.Loading -> Text("Cargando...")
                is UiState.Error -> ErrorBox(s.message)
                is UiState.Success -> {
                    val age = s.data.age
                    if (age == null) {
                        Text("No hay datos de edad para \"${s.data.name}\".", textAlign = TextAlign.Center)
                    } else {
                        val stage = stageFor(age)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = stage.color.copy(alpha = 0.12f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(120.dp).clip(CircleShape).background(stage.color),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(stage.icon, contentDescription = stage.label, tint = Color.White, modifier = Modifier.size(80.dp))
                                }
                                Text(stage.label, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = stage.color)
                                Text("$age años", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                                Text(stage.message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                else -> Text("Escribe un nombre para estimar su edad.")
            }
        }
    }
}
