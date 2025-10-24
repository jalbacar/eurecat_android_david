
package com.example.visualizadorposts.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.visualizadorposts.viewmodel.PostDetailViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Composable que representa la pantalla de detalle de una publicación.
 * Muestra el título y el cuerpo completos de un post específico
 *
 * @param viewModel La instancia de [PostDetailViewModel] inyectada por Koin, responsable de la lógica.
 */
@Composable
fun PostDetailScreen(
    viewModel: PostDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }


    uiState.userMessage?.let {
        LaunchedEffect(uiState.userMessage) {
            snackbarHostState.showSnackbar(it)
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
                // Muestra un indicador de carga si se está cargando y no hay datos previos.
                uiState.isLoading && uiState.post == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                // Muestra un mensaje de error si la carga falla y no hay datos en caché.
                uiState.userMessage != null && uiState.post == null -> {
                    Text(
                        text = uiState.userMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                // Muestra los detalles de la publicación cuando están disponibles.
                uiState.post != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()) // Permite el scroll si el contenido es largo
                            .padding(16.dp)
                    ) {
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = uiState.post!!.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider()
                                Text(
                                    text = uiState.post!!.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5 // Aumenta el interlineado para mejorar la legibilidad
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
