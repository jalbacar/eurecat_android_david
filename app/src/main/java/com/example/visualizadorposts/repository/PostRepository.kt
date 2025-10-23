
package com.example.visualizadorposts.repository

import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.PostDao
import com.example.visualizadorposts.data.Resource
import com.example.visualizadorposts.data.toEntity
import com.example.visualizadorposts.data.toPost
import com.example.visualizadorposts.network.PostApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


interface PostRepository {
    fun getPosts(): Flow<Resource<List<Post>>>
    fun getPostById(id: Int): Flow<Resource<Post?>>
}

class PostRepositoryImpl(
    private val apiService: PostApiService,
    private val postDao: PostDao
) : PostRepository {

    override fun getPosts(): Flow<Resource<List<Post>>> = flow {
        // emitir loading con los datos cacheados
        emit(Resource.Loading(data = postDao.getAllSuspend().map { it.toPost() }))

        try {
            //intenta obtener losd atos de la apo
            val remotePosts = apiService.getPosts()
            postDao.upsertAll(remotePosts.map { it.toEntity() })

            //emitir succes con los datos de la bd
            emit(Resource.Success(postDao.getAllSuspend().map { it.toPost() }))
        } catch (e: Exception) {
            //emitmos error pero mantemoes los datos cacehados
            emit(Resource.Error(
                message = "Erro, mostrando datos en cache.",
                data = postDao.getAllSuspend().map { it.toPost() }
            ))
        }
    }
//Lo mismo que el de arriba pero por id
    override fun getPostById(id: Int): Flow<Resource<Post?>> = flow {
        emit(Resource.Loading(data = postDao.getByIdSuspend(id)?.toPost()))

        try {
            apiService.getPostById(id)?.let {
                postDao.upsertAll(listOf(it.toEntity()))
            }
            emit(Resource.Success(postDao.getByIdSuspend(id)?.toPost()))
        } catch (e: Exception) {
            emit(Resource.Error(
                message = "Erro, mostrando datos en cache..",
                data = postDao.getByIdSuspend(id)?.toPost()
            ))
        }
    }
}
