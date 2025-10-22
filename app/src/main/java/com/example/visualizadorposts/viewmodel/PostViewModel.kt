package com.example.visualizadorposts.viewmodel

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


data class PostListUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

//Recibe el repostiroio
class PostViewModel(private val postRepository: PostRepository) : ViewModel() {

    //Parte privada
    private val _uiState = MutableStateFlow(PostListUiState())
    // Pate publica.
    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()

    init {

        initialLoad()
    }

    private fun initialLoad() {
        //OBseervar la base da datos
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            postRepository.getPosts()
                .catch { e ->

                    _uiState.update { it.copy(error = "Error al cargar datos locales: ${e.message}", isLoading = false) }
                }
                .collect { posts ->

                    _uiState.update { it.copy(posts = posts, isLoading = false) }
                }
        }


        refreshPosts()
    }

    /**
     Lanza un estado de los POst de la api, el resultado se guardara en room (lo que pide el enunciado)
     */
    fun refreshPosts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            postRepository.refreshPosts()

        }
    }
}
