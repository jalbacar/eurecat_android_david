
package com.example.visualizadorposts.ui.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.viewmodel.PostViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Composable que representa la pantalla principal que muestra una lista de publicaciones.
 * Gestiona y muestra los diferentes estados de la UI (carga, error, éxito).
 *
 * @param viewModel La instancia de [PostViewModel] inyectada por Koin, responsable de la lógica.
 * @param onPostClick Callback que se invoca cuando el usuario pulsa en una publicación, 
 * pasando el ID de la misma.
 */
@Composable
fun PostListScreen(
    viewModel: PostViewModel = koinViewModel(),
    onPostClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muestra un Snackbar solo para errores no críticos (cuando ya hay datos en pantalla).
    uiState.userMessage?.let { message ->
        if (uiState.posts.isNotEmpty()) {
            LaunchedEffect(message, snackbarHostState) {
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // Muestra un indicador de progreso durante la carga inicial.
                uiState.isLoading && uiState.posts.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                // Muestra un mensaje de error y un botón para reintentar si la carga falla y no hay datos en caché.
                uiState.userMessage != null && uiState.posts.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.userMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Button(onClick = { viewModel.loadPosts() }) {
                            Text("Reintentar")
                        }
                    }
                }
                // Muestra la lista de publicaciones.
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(uiState.posts) { post ->
                            PostItem(post = post, onPostClick = onPostClick)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Composable que muestra un único elemento de la lista de publicaciones en una Card.
 *
 * @param post El objeto [Post] a mostrar.
 * @param onPostClick Callback que se invoca al hacer clic en la tarjeta, pasando el ID de la publicación.
 */
@Composable
fun PostItem(post: Post, onPostClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onPostClick(post.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
