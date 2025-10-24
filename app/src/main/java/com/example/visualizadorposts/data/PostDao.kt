package com.example.visualizadorposts.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para las publicaciones ([PostEntity]).
 * Proporciona los métodos que el resto de la app utiliza para interactuar con los datos
 * en la tabla 'posts'.
 */
@Dao
interface PostDao {

    /**
     * Obtiene todas las publicaciones de la base de datos como un [Flow].
     * El Flow emitirá una nueva lista de publicaciones cada vez que los datos cambien.
     * Todo y que los datos no cambien
     * @return Un [Flow] que emite una lista de [PostEntity].
     */
    @Query("SELECT * FROM posts")
    fun getAll(): Flow<List<PostEntity>>


    @Query("SELECT * FROM posts WHERE id = :id")
    fun getById(id: Int): Flow<PostEntity?>


    @Query("SELECT * FROM posts")
    suspend fun getAllSuspend(): List<PostEntity>


    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getByIdSuspend(id: Int): PostEntity?


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(posts: List<PostEntity>)
}
