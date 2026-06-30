package com.reynoteja.cajaherramientas.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import coil.compose.AsyncImage
import com.reynoteja.cajaherramientas.common.ErrorBox
import com.reynoteja.cajaherramientas.common.LoadingBox
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.PokemonResponse
import com.reynoteja.cajaherramientas.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PokemonScreen(navController: NavController) {
    var name by remember { mutableStateOf("pikachu") }
    var state by remember { mutableStateOf<UiState<PokemonResponse>>(UiState.Idle) }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val player = remember { MediaPlayer() }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    fun playCry(url: String) {
        runCatching {
            player.reset()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            player.setDataSource(url)
            player.setOnPreparedListener { it.start() }
            player.prepareAsync()
        }.onFailure {
            Toast.makeText(context, "No se pudo reproducir el sonido", Toast.LENGTH_SHORT).show()
        }
    }

    fun search() {
        if (name.isBlank()) return
        keyboard?.hide()
        state = UiState.Loading
        scope.launch {
            state = try {
                val url = "https://pokeapi.co/api/v2/pokemon/${name.trim().lowercase()}"
                UiState.Success(RetrofitClient.api.getPokemon(url))
            } catch (e: Exception) {
                UiState.Error("No se encontró el Pokémon \"$name\".")
            }
        }
    }

    ToolScaffold(Screen.Pokemon.title, navController) { mod ->
        Column(
            modifier = mod.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del Pokémon") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() })
            )
            Button(onClick = ::search, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("  Buscar Pokémon")
            }

            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message)
                is UiState.Success -> {
                    val p = s.data
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                p.name?.replaceFirstChar { it.uppercase() } ?: "—",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val imageUrl = p.sprites?.other?.officialArtwork?.frontDefault
                                ?: p.sprites?.frontDefault
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = p.name,
                                modifier = Modifier.size(200.dp)
                            )
                            Text("Experiencia base: ${p.baseExperience ?: "—"}", style = MaterialTheme.typography.titleMedium)

                            Text("Habilidades", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                p.abilities.orEmpty().forEach { slot ->
                                    AssistChip(
                                        onClick = {},
                                        label = { Text(slot.ability?.name ?: "—") }
                                    )
                                }
                            }

                            val cry = p.cries?.latest
                            Button(
                                onClick = { cry?.let { playCry(it) } },
                                enabled = cry != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null)
                                Text("  Reproducir sonido")
                            }
                        }
                    }
                }
                else -> Text("Busca un Pokémon por su nombre (ej: pikachu, charizard).")
            }
        }
    }
}
