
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
//Estado de la vista
data class PostListUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

class PostViewModel(private val postRepository: PostRepository) : ViewModel() {
    //Parte privada
    private val _uiState = MutableStateFlow(PostListUiState())
    //Parte publica
    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()
    //Inicilizacion
    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            postRepository.getPosts().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(
                                isLoading = true,
                                posts = resource.data ?: it.posts //MOstrar datos en cache mientras carga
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
                                posts = resource.data ?: it.posts, //Mantener losd atos en cache en caso de error
                                userMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }
}
