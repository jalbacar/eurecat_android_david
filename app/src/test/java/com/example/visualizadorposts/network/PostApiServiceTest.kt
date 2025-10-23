package com.example.visualizadorposts.network

import io.ktor.client.* 
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.* 
import io.ktor.serialization.kotlinx.json.*
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Test

@ExperimentalCoroutinesApi
class PostApiServiceTest {

    @Test
    fun `getPosts deserializes response correctly`() = runTest {
        // GIVEN
        val mockJsonResponse = """[
            {
                "userId": 1,
                "id": 1,
                "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
                "body": "quia et suscipit\\nsuscipit recusandae consequuntur expedita et cum\\nreprehenderit molestiae ut ut quas totam\\nnostrum rerum est autem sunt rem eveniet architecto"
            },
            {
                "userId": 1,
                "id": 2,
                "title": "qui est esse",
                "body": "est rerum tempore vitae\\nsequi sint nihil reprehenderit dolor beatae ea dolores neque\\nfugiat blanditiis voluptate porro vel nihil molestiae ut reiciendis\\nqui aperiam non debitis possimus qui neque nisi nulla"
            }
        ]"""


        val mockEngine = MockEngine {
            respond(
                content = mockJsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { isLenient = true; ignoreUnknownKeys = true })
            }
        }

        // WHEN
        val service = PostApiServiceImpl(httpClient)
        val posts = service.getPosts()

        // THEN
        assertEquals(2, posts.size)
        assertEquals(1, posts[0].id)
        assertEquals("qui est esse", posts[1].title)
    }

    @Test
    fun `getPostById deserializes single object correctly`() = runTest {
        // GIVEN: Un JSON de un solo post (hecho con ia)
        val mockJsonResponse = """{
            "userId": 1,
            "id": 1,
            "title": "Test Title",
            "body": "Test Body"
        }"""

        val mockEngine = MockEngine { request ->
            // Verificamos que la URL solicitada es la correcta
            assertEquals("/posts/1", request.url.encodedPath)
            respond(
                content = mockJsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { isLenient = true; ignoreUnknownKeys = true })
            }
        }

        // WHEN
        val service = PostApiServiceImpl(httpClient)
        val post = service.getPostById(1)

        // THEN
        assertEquals(1, post?.id)
        assertEquals("Test Title", post?.title)
    }

    @Test
    fun `getPosts returns empty list on network error`() = runTest {
        // GIVEN MOckengine da un error en el repostiroio
        val mockEngine = MockEngine {
            respond(
                content = "Error de servidor",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, "text/plain")
            )
        }

        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { isLenient = true; ignoreUnknownKeys = true })
            }
        }

        // WHEN:
        val service = PostApiServiceImpl(httpClient)
        val posts = service.getPosts()

        // THEN
        assertEquals(true, posts.isEmpty())
    }
}