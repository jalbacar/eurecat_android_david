package com.example.visualizadorposts.di

import com.example.visualizadorposts.network.PostApiService
import com.example.visualizadorposts.network.PostApiServiceImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * Módulo de Koin para las dependencias de red (Ktor).
 */
val networkModule = module {
    /**
     * Proporciona una instancia única (singleton) de HttpClient
     */
    single {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
    }

    /**
     * Proporciona una instancia única de PostApiServiceImpl y la vincula a la interfaz PostApiService.
     * Koin inyectará automáticamente el HttpClient (definido arriba) en el constructor de PostApiServiceImpl.
     */
    single<PostApiService> { PostApiServiceImpl(get()) }
}
