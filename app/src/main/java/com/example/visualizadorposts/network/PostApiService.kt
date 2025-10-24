package com.example.visualizadorposts.network

import com.example.visualizadorposts.data.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

private const val BASE_URL = "https://jsonplaceholder.typicode.com"

/**
 * Interfaz que define las operaciones de red para obtener publicaciones de la API.
 * Abstrae la capa de red del resto de la aplicación.
 */
interface PostApiService {

    suspend fun getPosts(): List<Post>

    suspend fun getPostById(id: Int): Post?
}

/**
 * Implementación de [PostApiService] que utiliza Ktor para realizar las peticiones HTTP.
 * @param client El cliente [HttpClient] de Ktor utilizado para hacer las llamadas de red.
 * Las excepciones son capturadas por el repo
 */
class PostApiServiceImpl(private val client: HttpClient) : PostApiService {
    override suspend fun getPosts(): List<Post> {

        return client.get("$BASE_URL/posts").body()
    }

    override suspend fun getPostById(id: Int): Post? {

        return client.get("$BASE_URL/posts/$id").body()
    }
}
