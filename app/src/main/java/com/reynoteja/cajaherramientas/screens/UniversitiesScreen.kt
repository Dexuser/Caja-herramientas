package com.reynoteja.cajaherramientas.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.reynoteja.cajaherramientas.common.ErrorBox
import com.reynoteja.cajaherramientas.common.LoadingBox
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.University
import com.reynoteja.cajaherramientas.navigation.Screen
import kotlinx.coroutines.launch

@Composable
fun UniversitiesScreen(navController: NavController) {
    var country by remember { mutableStateOf("Dominican Republic") }
    var state by remember { mutableStateOf<UiState<List<University>>>(UiState.Idle) }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    fun search() {
        if (country.isBlank()) return
        keyboard?.hide()
        state = UiState.Loading
        scope.launch {
            state = try {
                UiState.Success(RetrofitClient.api.getUniversities(country.trim()))
            } catch (e: Exception) {
                UiState.Error("No se pudieron cargar las universidades: ${e.message}")
            }
        }
    }

    ToolScaffold(Screen.Universities.title, navController) { mod ->
        Column(modifier = mod.fillMaxSize().padding(16.dp)) {
            Text(
                "Escribe el país en inglés (ej: Dominican Republic, Mexico, Spain).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("País (en inglés)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() })
            )
            Button(onClick = ::search, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("  Buscar universidades")
            }

            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message)
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Text("No se encontraron universidades para ese país.")
                    } else {
                        Text(
                            "${s.data.size} universidades encontradas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(s.data) { uni ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Text(
                                                "  ${uni.name ?: "—"}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        uni.domains?.firstOrNull()?.let { domain ->
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                                                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                                Text(domain, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                        uni.webPages?.firstOrNull()?.let { web ->
                                            TextButton(onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
                                                }
                                            }) {
                                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                                Text("Visitar: $web")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Text("Presiona buscar para ver las universidades.")
            }
        }
    }
}
