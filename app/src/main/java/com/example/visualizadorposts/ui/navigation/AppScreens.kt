package com.example.visualizadorposts.ui.navigation

//Esta es la lsita de screens que hay en la aplicación
sealed class AppScreens(val route: String) {
    //EL listado de Posts (PostView)
    object PostList : AppScreens("post_list")
    //El detalle de Post(PostDetail)
    object PostDetail : AppScreens("post_detail/{postId}") {
        fun createRoute(postId: Int) = "post_detail/$postId"
    }
}
