
package com.example.visualizadorposts.data

/**
 * Convierte un objeto [PostEntity] (de la base de datos local) a un objeto [Post]
 * @return Una instancia de [Post] con los mismos datos.
 */
sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T>(data: T? = null) : Resource<T>(data)
}
