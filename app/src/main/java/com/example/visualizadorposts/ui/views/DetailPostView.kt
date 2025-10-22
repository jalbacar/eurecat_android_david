package com.example.visualizadorposts.ui.views


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.visualizadorposts.viewmodel.PostDetailViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun PostDetailScreen(
    //Carga con koin!
    viewModel: PostDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when {

            uiState.isLoading && uiState.post == null -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            uiState.error != null -> {
                Text(
                    text = "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            uiState.post != null -> {
                Column {
                    Text(uiState.post!!.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(uiState.post!!.body, style = MaterialTheme.typography.bodyLarge)
                    if (uiState.offlineMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(uiState.offlineMessage!!, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}
