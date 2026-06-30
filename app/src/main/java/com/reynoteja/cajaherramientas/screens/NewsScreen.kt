package com.reynoteja.cajaherramientas.screens

import android.content.Intent
import android.net.Uri
import android.text.Html
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.reynoteja.cajaherramientas.common.ErrorBox
import com.reynoteja.cajaherramientas.common.LoadingBox
import com.reynoteja.cajaherramientas.common.ToolScaffold
import com.reynoteja.cajaherramientas.common.UiState
import com.reynoteja.cajaherramientas.data.RetrofitClient
import com.reynoteja.cajaherramientas.data.model.WpPost
import com.reynoteja.cajaherramientas.navigation.Screen

private fun String?.stripHtml(): String =
    if (this.isNullOrBlank()) ""
    else Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY).toString().trim()

@Composable
fun NewsScreen(navController: NavController) {
    var state by remember { mutableStateOf<UiState<List<WpPost>>>(UiState.Loading) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        state = try {
            UiState.Success(RetrofitClient.api.getWpPosts())
        } catch (e: Exception) {
            UiState.Error("No se pudieron cargar las noticias: ${e.message}")
        }
    }

    ToolScaffold(Screen.News.title, navController) { mod ->
        Column(modifier = mod.fillMaxSize().padding(16.dp)) {
            // Logo de la web hecha con WordPress (Kinsta)
            AsyncImage(
                model = "https://logo.clearbit.com/kinsta.com",
                contentDescription = "Logo Kinsta",
                modifier = Modifier.fillMaxWidth().height(70.dp).padding(8.dp)
            )
            Text(
                "Últimas noticias de kinsta.com",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message)
                is UiState.Success -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(s.data) { post ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        post.title?.rendered.stripHtml(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        post.excerpt?.rendered.stripHtml(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(top = 6.dp),
                                        maxLines = 4
                                    )
                                    post.link?.let { link ->
                                        TextButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                            Text("Visitar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
