package com.example.visualizadorposts.viewmodel

import androidx.lifecycle.SavedStateHandle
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
 * Representa el estado de la UI para la pantalla de detalle de una publicación.
 *
 * @property post La publicación que se está mostrando. Puede ser nulo inicialmente.
 * @property isLoading Indica si se está cargando la información de la publicación.
 * @property userMessage Un mensaje para mostrar al usuario (por ejemplo, un error).
 */
data class PostDetailUiState(
    val post: Post? = null,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

/**
 * ViewModel para la pantalla de detalle de una publicación.
 * Es responsable de obtener los detalles de una publicación específica y de gestionar el estado de la UI.
 *
 * @param postRepository El repositorio para acceder a los datos de las publicaciones.
 * @param savedStateHandle Manejador del estado guardado, utilizado para recuperar el ID de la publicación.
 */
class PostDetailViewModel(
    private val postRepository: PostRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostDetailUiState())
    /**
     * El estado de la UI, expuesto como un [StateFlow] para ser observado por la UI.
     */
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    // Obtiene el ID del post de los argumentos de navegación.
    private val postId: Int = checkNotNull(savedStateHandle["postId"])

    init {
        loadPostDetails()
    }

    /**
     * Carga los detalles de la publicación correspondiente al [postId].
     * Lanza una corrutina para observar los cambios en los datos desde el repositorio
     * y actualiza el [_uiState] en consecuencia, gestionando los estados de carga, éxito y error.
     */
    private fun loadPostDetails() {
        viewModelScope.launch {
            postRepository.getPostById(postId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(
                                isLoading = true,
                                post = resource.data ?: it.post // Muestra datos antiguos mientras carga
                            )
                        }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                post = resource.data,
                                userMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                post = resource.data ?: it.post, // Muestra datos antiguos si hay error
                                userMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }
}
