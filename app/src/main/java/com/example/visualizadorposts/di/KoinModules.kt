package com.example.visualizadorposts.di

import com.example.visualizadorposts.data.AppDatabase
import com.example.visualizadorposts.repository.PostRepository
import com.example.visualizadorposts.repository.PostRepositoryImpl
import com.example.visualizadorposts.viewmodel.PostDetailViewModel
import com.example.visualizadorposts.viewmodel.PostViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Módulo de Koin para las dependencias relacionadas con la capa de datos.
 * Proporciona la instancia de la base de datos Room y el DAO de publicaciones.
 */
val dataModule = module {
    // Proporciona una instancia única (singleton) de AppDatabase.
    single { AppDatabase.getInstance(androidContext()) }
    // Proporciona una instancia única del PostDao, obtenida desde AppDatabase.
    single { get<AppDatabase>().postDao() }
}

/**
 * Módulo de Koin para los repositorios.
 * Proporciona la implementación del repositorio de publicaciones.
 */
val repositoryModule = module {
    // Proporciona una instancia única de PostRepositoryImpl y la vincula a la interfaz PostRepository.
    singleOf(::PostRepositoryImpl) bind PostRepository::class
}

/**
 * Módulo de Koin para los ViewModels.
 */
val viewModelModule = module {
    viewModelOf(::PostViewModel)
    viewModelOf(::PostDetailViewModel)
}
