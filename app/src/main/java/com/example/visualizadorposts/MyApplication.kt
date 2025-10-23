package com.example.visualizadorposts

import android.app.Application
import com.example.visualizadorposts.di.dataModule
import com.example.visualizadorposts.di.networkModule
import com.example.visualizadorposts.di.repositoryModule
import com.example.visualizadorposts.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MyApplication)
            // Cargamos todos los módulos de la aplicación
            modules(dataModule, repositoryModule, viewModelModule, networkModule)
        }
    }
}
