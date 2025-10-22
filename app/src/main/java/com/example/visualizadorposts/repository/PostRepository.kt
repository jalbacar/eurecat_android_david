package com.example.visualizadorposts.repository

import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.PostDao
import com.example.visualizadorposts.data.toEntity
import com.example.visualizadorposts.data.toPost
import com.example.visualizadorposts.network.PostApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/* Repostiroio de la aplicaicon
 */
interface PostRepository {

    fun getPosts(): Flow<List<Post>>


    suspend fun refreshPosts()

    fun getPostById(id: Int): Flow<Post?>
}

/*
 La implementacion real del repostiroio
 */
class PostRepositoryImpl(
    private val apiService: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    /**
     Deuleve la lista de post direcaten de local, hace un mapeo para paasarlos a post que son intereprtables a la api
     */
    override fun getPosts(): Flow<List<Post>> {
        return postDao.getAll().map { entities ->
            entities.map { it.toPost() }
        }
    }

    /**
        Obteneomos los post mas recientes desde la api.
     */
    override suspend fun refreshPosts() {
        try {
            val remotePosts = apiService.getPosts()
            postDao.upsertAll(remotePosts.map { it.toEntity() })
        } catch (e: Exception) {
            // El error de red no interrumpe el flujo local.
            println("Error refreshing posts: ${e.message}")
        }
    }


    override fun getPostById(id: Int): Flow<Post?> {
        return postDao.getById(id).map { it?.toPost() }
    }
}
