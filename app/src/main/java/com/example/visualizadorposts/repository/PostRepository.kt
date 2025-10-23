
package com.example.visualizadorposts.repository

import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.PostDao
import com.example.visualizadorposts.data.Resource
import com.example.visualizadorposts.data.toEntity
import com.example.visualizadorposts.data.toPost
import com.example.visualizadorposts.network.PostApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface PostRepository {
    fun getPosts(): Flow<Resource<List<Post>>>
    fun getPostById(id: Int): Flow<Resource<Post?>>
}

class PostRepositoryImpl(
    private val apiService: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    override fun getPosts(): Flow<Resource<List<Post>>> {
        return postDao.getAll()
            .map { posts -> 
                Resource.Success(posts.map { it.toPost() }) as Resource<List<Post>>
            }
            .onStart {
                emit(Resource.Loading())
                try {
                    val remotePosts = apiService.getPosts()
                    postDao.upsertAll(remotePosts.map { it.toEntity() })
                } catch (e: Exception) {
                }
            }
    }

    override fun getPostById(id: Int): Flow<Resource<Post?>> {
        return postDao.getById(id)
            .map { post -> 
                Resource.Success(post?.toPost()) as Resource<Post?>
            }
            .onStart {
                emit(Resource.Loading())
                try {
                    apiService.getPostById(id)?.let {
                        postDao.upsertAll(listOf(it.toEntity()))
                    }
                } catch (e: Exception) {
                    emit(Resource.Error("Error"))
                }
            }
    }
}
