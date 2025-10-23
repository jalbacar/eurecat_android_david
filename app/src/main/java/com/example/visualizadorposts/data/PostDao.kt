package com.example.visualizadorposts.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    // Metdos que devuelven flow
    @Query("SELECT * FROM posts")
    fun getAll(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    fun getById(id: Int): Flow<PostEntity?>

    // Metdos que devuelven suspend
    @Query("SELECT * FROM posts")
    suspend fun getAllSuspend(): List<PostEntity>

    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getByIdSuspend(id: Int): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(posts: List<PostEntity>)
}
