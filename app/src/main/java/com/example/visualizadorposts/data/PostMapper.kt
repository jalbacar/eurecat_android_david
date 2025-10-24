package com.example.visualizadorposts.data

/**
 * Convierte un objeto [Post] (api) a un objeto [PostEntity] (LOCAL)
 * Este enfoque permite desacoplar el modelo de datos de la API del modelo de la base de datos,
 * Esto permite ajustar facilmente si hubiese cambios en la apoi
 *
 * @return Una instancia de [PostEntity] con los mismos datos.
 */
fun Post.toEntity(): PostEntity {
    return PostEntity(
        id = id,
        userId = userId,
        title = title,
        body = body
    )
}

/**
 * Convierte un objeto [PostEntity] (de la base de datos local) a un objeto [Post]
 * @return Una instancia de [Post] con los mismos datos.
 */
fun PostEntity.toPost(): Post {
    return Post(
        id = id,
        userId = userId,
        title = title,
        body = body
    )
}
