package com.example.visualizadorposts.network

import com.example.visualizadorposts.data.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

private const val BASE_URL = "https://jsonplaceholder.typicode.com"

interface PostApiService {
    suspend fun getPosts(): List<Post>
    suspend fun getPostById(id: Int): Post?
}

class PostApiServiceImpl(private val client: HttpClient) : PostApiService {
    override suspend fun getPosts(): List<Post> {
        return try {
            client.get("$BASE_URL/posts").body()
        } catch (e: Exception) {
            println("Error getting posts: ${e.message}")
            emptyList()
        }
    }

    override suspend fun getPostById(id: Int): Post? {
        return try {
            client.get("$BASE_URL/posts/$id").body()
        } catch (e: Exception) {
            println("Error getting post by id: ${e.message}")
            null
        }
    }
}
