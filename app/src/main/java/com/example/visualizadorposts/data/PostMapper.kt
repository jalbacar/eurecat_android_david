package com.example.visualizadorposts.data
//Mapeo de un tipo de post al otro, es basicamente lo mismo
//Pero asi es mas escalable, puede que los datos que recibamso de la api cambien en un futuro
//LO cual haria que tuviesemos incongurencias en la base de dtaos.
fun Post.toEntity(): PostEntity {
    return PostEntity(
        id = id,
        userId = userId,
        title = title,
        body = body
    )
}

fun PostEntity.toPost(): Post {
    return Post(
        id = id,
        userId = userId,
        title = title,
        body = body
    )
}
