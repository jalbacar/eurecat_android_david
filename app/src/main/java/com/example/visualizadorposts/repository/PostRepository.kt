package com.example.visualizadorposts.repository

import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.PostDao
import com.example.visualizadorposts.data.toEntity
import com.example.visualizadorposts.data.toPost
import com.example.visualizadorposts.network.PostApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PostRepository {
    fun getPosts(): Flow<List<Post>>
    suspend fun refreshPosts()
    fun getPostById(id: Int): Flow<Post?>
    suspend fun refreshPostById(id: Int)
}

class PostRepositoryImpl(
    private val apiService: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    override fun getPosts(): Flow<List<Post>> {
        return postDao.getAll().map { entities ->
            entities.map { it.toPost() }
        }
    }

    override suspend fun refreshPosts() {
        try {
            val remotePosts = apiService.getPosts()
            postDao.upsertAll(remotePosts.map { it.toEntity() })
        } catch (e: Exception) {
            println("Error refreshing posts: ${e.message}")
        }
    }
//FUnciones para coger el id del post y refrescarlo, añadiddas para el apartado de detalle
    override fun getPostById(id: Int): Flow<Post?> {
        return postDao.getById(id).map { it?.toPost() }
    }

    override suspend fun refreshPostById(id: Int) {
        try {
            apiService.getPostById(id)?.let {
                postDao.upsertAll(listOf(it.toEntity()))
            }
        } catch (e: Exception) {
            println("Error refreshing post by id: ${e.message}")
        }
    }
}
