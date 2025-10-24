package com.example.visualizadorposts.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.visualizadorposts.ui.views.PostDetailScreen
import com.example.visualizadorposts.ui.views.PostListScreen

/**
 * Composable principal de la aplicación que configura la estructura básica de la UI,
 * incluyendo la barra de navegación superior (TopAppBar) y el host de navegación.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreenRoute = backStackEntry?.destination?.route ?: AppScreens.PostList.route

    // Determina el título de la TopAppBar basándose en la ruta actual.
    val screenTitle = if (currentScreenRoute.startsWith(AppScreens.PostDetail.route.substringBefore("/"))) {
        "Detalle del Post"
    } else {
        "Lista de Posts"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    // Muestra el botón de "atrás" solo si hay una pantalla anterior en la pila de navegación.
                    if (navController.previousBackStackEntry != null) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}


@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppScreens.PostList.route, // La pantalla inicial es la lista de posts
        modifier = modifier
    ) {
        // Ruta para la pantalla de la lista de posts.
        composable(route = AppScreens.PostList.route) {
            PostListScreen(onPostClick = { postId ->
                // Navega a la pantalla de detalle cuando se hace clic en un post.
                navController.navigate(AppScreens.PostDetail.createRoute(postId))
            })
        }
        
        // Ruta para la pantalla de detalle, que espera un argumento "postId".
        composable(
            route = AppScreens.PostDetail.route,
            arguments = listOf(navArgument("postId") { type = NavType.IntType }) // Define el tipo del argumento.
        ) {
            PostDetailScreen()
        }
    }
}
