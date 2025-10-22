package com.example.visualizadorposts.data

import androidx.room.Entity
import androidx.room.PrimaryKey
//Base de datos en local de ROom
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)
