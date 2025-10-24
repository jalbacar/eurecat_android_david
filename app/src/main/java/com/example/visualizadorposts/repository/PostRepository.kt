package com.example.visualizadorposts.repository

import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.PostDao
import com.example.visualizadorposts.data.Resource
import com.example.visualizadorposts.data.toEntity
import com.example.visualizadorposts.data.toPost
import com.example.visualizadorposts.network.PostApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Interfaz para el repositorio de publicaciones.
 * Define las operaciones de datos para las publicaciones, abstrayendo las fuentes de datos.
 */
interface PostRepository {
    fun getPosts(): Flow<Resource<List<Post>>>
    fun getPostById(id: Int): Flow<Resource<Post?>>
}

/**
 * Implementación de [PostRepository]
 *
 * @param apiService El servicio de red (Ktor) para obtener datos remotos.
 * @param postDao El DAO (Room) para acceder a los datos de la base de datos local.
 */
class PostRepositoryImpl(
    private val apiService: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    override fun getPosts(): Flow<Resource<List<Post>>> = flow {
        emit(Resource.Loading())

        try {
            val remotePosts = apiService.getPosts()
            postDao.upsertAll(remotePosts.map { it.toEntity() })
            emit(Resource.Success(remotePosts))

        } catch (e: Exception) {
            // Si la red falla, emitimos primero los datos de la caché y LUEGO el error.
            // De esta forma, el estado final en el ViewModel contiene el mensaje de error.

            val cachedPosts = postDao.getAllSuspend().map { it.toPost() }
            emit(Resource.Success(cachedPosts))

            val errorMessage = "No se pudo conectar con el servidor. Mostrando datos locales."
            emit(Resource.Error(errorMessage))
        }
    }

    override fun getPostById(id: Int): Flow<Resource<Post?>> = flow {
        emit(Resource.Loading())
        try {
            val remotePost = apiService.getPostById(id)
            if (remotePost != null) {
                postDao.upsertAll(listOf(remotePost.toEntity()))
                emit(Resource.Success(remotePost))
            } else {
                val cachedPost = postDao.getByIdSuspend(id)?.toPost()
                emit(Resource.Success(cachedPost))
                emit(Resource.Error("El post no fue encontrado en el servidor."))
            }
        } catch (e: Exception) {
            val cachedPost = postDao.getByIdSuspend(id)?.toPost()
            emit(Resource.Success(cachedPost))
            emit(Resource.Error("Error de red. Mostrando datos locales."))
        }
    }
}
