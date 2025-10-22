package com.example.visualizadorposts.network

import com.example.visualizadorposts.data.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

interface PostApiService {
    suspend fun getPosts(): List<Post>
    suspend fun getPostById(id: Int): Post?

    companion object {
        internal const val BASE_URL = "https://jsonplaceholder.typicode.com"
        fun create(): PostApiService {
            return PostApiServiceImpl(
                client = HttpClient(CIO) {
                    install(ContentNegotiation) {
                        json(Json {
                            ignoreUnknownKeys = true
                            prettyPrint = true
                            isLenient = true
                        })
                    }
                }
            )
        }
    }
}

class PostApiServiceImpl(private val client: HttpClient) : PostApiService {
    override suspend fun getPosts(): List<Post> {
        return try {
            client.get("${PostApiService.BASE_URL}/posts").body()
        } catch (e: Exception) {
            println("Error getting posts: ${e.message}")
            emptyList()
        }
    }
    //Metodo para cogere los psot por id, sin uso aun , ya el buscaremos uno
    override suspend fun getPostById(id: Int): Post? {
        return try {
            client.get("${PostApiService.BASE_URL}/posts/$id").body()
        } catch (e: Exception) {
            println("Error getting post by id: ${e.message}")
            null
        }
    }
}
