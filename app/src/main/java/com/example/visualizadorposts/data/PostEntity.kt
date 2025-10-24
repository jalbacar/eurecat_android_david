package com.example.visualizadorposts.data

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * Representa los datos guardados en la base de datos ROOM
 *
 * @property userId El ID del usuario que creó la publicación.
 * @property id El ID único de la publicación.
 * @property title El título de la publicación.
 * @property body El contenido de la publicación.
 */
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)
