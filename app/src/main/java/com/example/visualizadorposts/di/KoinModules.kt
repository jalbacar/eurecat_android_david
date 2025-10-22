package com.example.visualizadorposts.di

import com.example.visualizadorposts.data.AppDatabase
import com.example.visualizadorposts.network.PostApiService
import com.example.visualizadorposts.repository.PostRepository
import com.example.visualizadorposts.repository.PostRepositoryImpl
import com.example.visualizadorposts.viewmodel.PostViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

//Koin para le modulo de datos
val dataModule = module {
    //INsntaica singleton de la api
    single { PostApiService.create() }

    // Instancia de ROom
    single { AppDatabase.getInstance(androidContext()) }

    // De la base de datos
    single { get<AppDatabase>().postDao() }
}

//Módulo de Koin para los repositorios.
val repositoryModule = module {
    // Inyectamos la API y el DAO y proveemos una instancia única del repositorio.
    single<PostRepository> { PostRepositoryImpl(get(), get()) }
}

//Para los viewmodels
val viewModelModule = module {
    //Koiin inyecta automaticamente el repositorio en el viemodel
    viewModelOf(::PostViewModel)
}
