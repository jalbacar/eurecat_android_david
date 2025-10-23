
package com.example.visualizadorposts.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.visualizadorposts.data.*
import com.example.visualizadorposts.network.PostApiService
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.spyk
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
    private lateinit var postDaoSpy: PostDao

    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()


        val realDao = db.postDao()

        postDaoSpy = spyk(realDao)

        postApiService = mockk(relaxed = true)

        repository = PostRepositoryImpl(postApiService, postDaoSpy)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `getPosts (happy path) emite carga con cache y luego exito con datos de red`() = runTest {
        // GIVEN
        val cachedPosts = listOf(PostEntity(1, 1, "Cached Title", "Cached Body"))
        val freshPosts = listOf(
            Post(1, 1, "Fresh Title 1", "Fresh Body 1"),
            Post(2, 2, "Fresh Title 2", "Fresh Body 2")
        )

        postDao.upsertAll(cachedPosts)
        coEvery { postApiService.getPosts() } returns freshPosts

        // WHEN
        repository.getPosts().test {
            // THEN
            val loadingState = awaitItem()
            assertTrue(loadingState is Resource.Loading)
            assertEquals(1, loadingState.data?.size)
            assertEquals("Cached Title", loadingState.data?.first()?.title)


            val successState = awaitItem()
            assertTrue(successState is Resource.Success)
            assertEquals(2, successState.data?.size)
            assertEquals("Fresh Title 1", successState.data?.first()?.title)

            // AND THEN
            coVerify { postApiService.getPosts() }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getPosts (network error) emite carga y luego error, pero mantiene datos de cache`() = runTest {
        // GIVEN:
        val cachedPosts = listOf(PostEntity(1, 1, "Cached Title", "Cached Body"))
        val networkError = RuntimeException("Network error")


        postDaoSpy.upsertAll(cachedPosts)

        coEvery { postApiService.getPosts() } throws networkError
        clearMocks(postDaoSpy, answers = false)
        // WHEN
        repository.getPosts().test {

            // THEN
            val loadingState = awaitItem()
            assertTrue(loadingState is Resource.Loading)
            assertEquals(1, loadingState.data?.size)
            assertEquals("Cached Title", loadingState.data?.first()?.title)

            // THEN
            val errorState = awaitItem()
            assertTrue(errorState is Resource.Error)
            assertEquals("Erro, mostrando datos en cache", errorState.message)

            assertEquals(1, errorState.data?.size)
            assertEquals("Cached Title", errorState.data?.first()?.title)

            coVerify(exactly = 1) { postApiService.getPosts() }
            coVerify(exactly = 0) { postDaoSpy.upsertAll(any()) }

            cancelAndIgnoreRemainingEvents()
        }
    }
}