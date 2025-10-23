package com.example.visualizadorposts.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostDetailUiState(
    val post: Post? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val offlineMessage: String? = null
)
//Clase viewmodel, cada una tiene un viewmodel
class PostDetailViewModel(
    private val postRepository: PostRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostDetailUiState())
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private val postId: Int = checkNotNull(savedStateHandle["postId"])

    init {
        loadPostDetails()
    }
    //Cargamos los detalles del post
    private fun loadPostDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            postRepository.getPostById(postId)
                .catch { e ->
                    _uiState.update { it.copy(error = "Error cargando el post: ${e.message}", isLoading = false) }
                }
                .collect { post ->
                    _uiState.update { it.copy(post = post, isLoading = false) }
                }
        }
        refreshPostDetails()
    }
//Funcion auxiliar para mostrar los datos o saber si estamos sin conexion
    fun refreshPostDetails() {
        viewModelScope.launch {
            val hadData = uiState.value.post != null
            postRepository.refreshPostById(postId)
            if (hadData && uiState.value.error != null) {
                _uiState.update { it.copy(offlineMessage = "Mostrando contenido sin conexión.") }
            }
        }
    }
}
