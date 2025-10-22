package com.example.visualizadorposts.di

import com.example.visualizadorposts.data.AppDatabase
import com.example.visualizadorposts.network.PostApiService
import com.example.visualizadorposts.repository.PostRepository
import com.example.visualizadorposts.repository.PostRepositoryImpl
import com.example.visualizadorposts.viewmodel.PostDetailViewModel
import com.example.visualizadorposts.viewmodel.PostViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { PostApiService.create() }
    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().postDao() }
}

val repositoryModule = module {
    singleOf(::PostRepositoryImpl) bind PostRepository::class
}

val viewModelModule = module {
    viewModelOf(::PostViewModel)
    viewModelOf(::PostDetailViewModel)
}
