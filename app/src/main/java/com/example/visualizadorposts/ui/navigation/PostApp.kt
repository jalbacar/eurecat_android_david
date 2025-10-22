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


@OptIn(ExperimentalMaterial3Api::class)

//FUncion de navegracion entre pantallas
@Composable
fun PostApp() {
    //NavController
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreenRoute = backStackEntry?.destination?.route ?: AppScreens.PostList.route
    //rutas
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
                    //SOlo muestra el boton de atras si estamos en la pantalla de detalle
                    if (navController.previousBackStackEntry != null) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atras",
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
//EL navHOst donde definicimos las rutas, tantas como tengamos (previemanete poniendolas en APpScreens obv)
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppScreens.PostList.route,
        modifier = modifier
    ) {
        composable(route = AppScreens.PostList.route) {
            PostListScreen(onPostClick = {
                navController.navigate(AppScreens.PostDetail.createRoute(it))
            })
        }
        composable(
            route = AppScreens.PostDetail.route,
            //Le pasamaso el ID! importante para la historia de usuario
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) {
            PostDetailScreen()
        }
    }
}
