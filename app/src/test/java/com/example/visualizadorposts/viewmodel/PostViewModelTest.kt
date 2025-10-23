
package com.example.visualizadorposts.viewmodel

import app.cash.turbine.test
import com.example.visualizadorposts.data.Post
import com.example.visualizadorposts.data.Resource
import com.example.visualizadorposts.repository.PostRepository
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class PostViewModelTest {

    private lateinit var postRepository: PostRepository
    private lateinit var viewModel: PostViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        postRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState reflects Loading and then Success from repository`() = runTest {
        // GIVEN
        val posts = listOf(Post(1, 1, "Title", "Body"))
        val flow = flowOf(Resource.Loading(), Resource.Success(posts))
        every { postRepository.getPosts() } returns flow

        // WHEN
        viewModel = PostViewModel(postRepository)

        // THEN
        viewModel.uiState.test {
            
            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)
            assertEquals(0, initialState.posts.size)

           
            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

           
            val successState = awaitItem()
            assertEquals(false, successState.isLoading)
            assertEquals(1, successState.posts.size)
            assertEquals("Title", successState.posts.first().title)

            cancelAndIgnoreRemainingEvents()
        }
    }
    //EL mismo test que el de arriba pero para el error
    @Test
    fun `uiState refleja Loading y luego Error desde el repositorio`() = runTest {
        //
        val errorMessage = "Network Error"
        val flow: Flow<Resource<List<Post>>> = flowOf(Resource.Loading(), Resource.Error(errorMessage, null))
        every { postRepository.getPosts() } returns flow

        //
        viewModel = PostViewModel(postRepository)

        //
        viewModel.uiState.test {

            val initialState = awaitItem()
            assertEquals(false, initialState.isLoading)


            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)


            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals(errorMessage, errorState.userMessage)
            assertEquals(0, errorState.posts.size)

            cancelAndIgnoreRemainingEvents()
        }
    }
}