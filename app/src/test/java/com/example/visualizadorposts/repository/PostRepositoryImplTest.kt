
package com.example.visualizadorposts.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.visualizadorposts.data.*
import com.example.visualizadorposts.network.PostApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class PostRepositoryImplTest {

    private lateinit var postApiService: PostApiService
    private lateinit var db: AppDatabase
    private lateinit var postDao: PostDao

    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        postDao = db.postDao()

        postApiService = mockk(relaxed = true)


        repository = PostRepositoryImpl(postApiService, postDao)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `getPosts con exito de red emite Loading y luego Success con datos de red`() = runTest {
        // GIVEN: Hay datos frescos en la red
        val freshPosts = listOf(
            Post(1, 1, "Fresh Title 1", "Fresh Body 1"),
            Post(2, 2, "Fresh Title 2", "Fresh Body 2")
        )
        coEvery { postApiService.getPosts() } returns freshPosts

        // WHEN: Se llama a getPosts
        repository.getPosts().test {
            // THEN: Primero emite Loading
            val loadingState = awaitItem()
            assertTrue(loadingState is Resource.Loading)

            // THEN: Luego emite Success con los datos de la red
            val successState = awaitItem()
            assertTrue(successState is Resource.Success)
            assertEquals(2, successState.data?.size)
            assertEquals("Fresh Title 1", successState.data?.first()?.title)

            // AND THEN: Verifica que la API fue llamada y los datos guardados en la BD
            coVerify { postApiService.getPosts() }
            val postsInDb = postDao.getAllSuspend()
            assertEquals(2, postsInDb.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getPosts con error de red emite Success con cache y luego Error`() = runTest {
        // GIVEN: Hay datos en la caché y la red falla
        val cachedPosts = listOf(PostEntity(1, 1, "Cached Title", "Cached Body"))
        postDao.upsertAll(cachedPosts)
        val networkError = RuntimeException("Network error")
        coEvery { postApiService.getPosts() } throws networkError

        // WHEN: Se llama a getPosts
        repository.getPosts().test {
            // THEN: Primero emite Loading
            val loadingState = awaitItem()
            assertTrue(loadingState is Resource.Loading)

            // THEN: Luego emite Success con los datos de la CACHÉ
            val successState = awaitItem()
            assertTrue(successState is Resource.Success)
            assertEquals(1, successState.data?.size)
            assertEquals("Cached Title", successState.data?.first()?.title)

            // THEN: Finalmente, emite el estado de Error
            val errorState = awaitItem()
            assertTrue(errorState is Resource.Error)
            assertEquals("No se pudo conectar con el servidor. Mostrando datos locales.", errorState.message)
            
            // AND THEN: Verifica que la API fue llamada pero no se guardó nada nuevo en la BD
            coVerify(exactly = 1) { postApiService.getPosts() }

            cancelAndIgnoreRemainingEvents()
        }
    }
}
