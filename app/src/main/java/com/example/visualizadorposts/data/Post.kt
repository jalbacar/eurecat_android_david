package com.example.visualizadorposts.data

import kotlinx.serialization.Serializable

/**
 * Representa una publicación individual obtenida desde la API.
 *
 * @property userId El ID del usuario que creó la publicación.
 * @property id El ID único de la publicación.
 * @property title El título de la publicación.
 * @property body El contenido de la publicación.
 */
@Serializable
data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
