package com.example.visualizadorposts.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.Resource
import com.example.visualizadorposts.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Representa el estado de la UI para la pantalla de la lista de publicaciones.
 *
 * @property posts La lista de publicaciones a mostrar. Vacía por defecto.
 * @property isLoading Indica si se están cargando nuevas publicaciones.
 * @property userMessage Un mensaje para el usuario (ej. un error de red).
 */
data class PostListUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

/**
 * ViewModel para la pantalla que muestra la lista de publicaciones.
 * Se encarga de obtener los posts desde el repositorio y de gestionar el estado de la UI.
 *
 * @param postRepository El repositorio para acceder a los datos de las publicaciones.
 */
class PostViewModel(private val postRepository: PostRepository) : ViewModel() {
    // Flujo de estado mutable y privado para gestionar el estado de la UI internamente.
    private val _uiState = MutableStateFlow(PostListUiState())
    // Flujo de estado público e inmutable para ser observado por la UI.
    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()
    
    // En el bloque de inicialización se llama a la función para cargar los posts.
    init {
        loadPosts()
    }

    /**
     * Obtiene las publicaciones desde el repositorio.
     * Lanza una corrutina y observa el flujo de datos del repositorio.
     * Actualiza el [_uiState] según los recursos emitidos (Loading, Success, Error).
     */
    fun loadPosts() {
        viewModelScope.launch {
            postRepository.getPosts().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(
                                isLoading = true,
                                // Muestra los datos cacheados mientras se actualiza en segundo plano.
                                posts = resource.data ?: it.posts 
                            )
                        }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                posts = resource.data ?: emptyList(),
                                userMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                // Mantiene los datos cacheados en caso de error de red.
                                posts = resource.data ?: it.posts, 
                                userMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }
}
