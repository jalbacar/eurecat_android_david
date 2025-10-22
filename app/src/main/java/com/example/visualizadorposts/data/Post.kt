package com.example.visualizadorposts.data

import kotlinx.serialization.Serializable
//POst provenientes de ktor
@Serializable
data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
