package com.example.visualizadorposts.ui.navigation

/**
 * Clase sellada que define todas las rutas de navegación de la aplicación.
 *
 * @property route La cadena de texto que representa la ruta para el grafo de navegación.
 */
sealed class AppScreens(val route: String) {
    /**
     * Representa la pantalla principal que muestra la lista de publicaciones.
     */
    object PostList : AppScreens("post_list")

    /**
     * Representa la pantalla de detalle de una publicación específica.
     * se incluye el id del post seleccionado
     */
    object PostDetail : AppScreens("post_detail/{postId}") {
        fun createRoute(postId: Int) = "post_detail/$postId"
    }
}
