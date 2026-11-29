package com.example.sanaescencia

import com.example.sanaescencia.model.Post
import com.example.sanaescencia.remote.ApiService
import com.example.sanaescencia.remote.RetrofitInstance
import com.example.sanaescencia.repository.PostRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PostRepositoryTest {

    private lateinit var repository: PostRepository
    private val mockApiService: ApiService = mockk()

    @Before
    fun setUp() {
        mockkObject(RetrofitInstance)
        coEvery { RetrofitInstance.api } returns mockApiService
        repository = PostRepository()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getPosts returns list of posts when api call is successful`() = runTest {
        val expectedPosts = listOf(
            Post(userId = 1, id = 1, title = "Title 1", body = "Body 1"),
            Post(userId = 1, id = 2, title = "Title 2", body = "Body 2")
        )
        coEvery { mockApiService.getPosts() } returns expectedPosts

        val result = repository.getPosts()

        assertEquals(expectedPosts, result)
        coVerify(exactly = 1) { mockApiService.getPosts() }
    }

    @Test(expected = Exception::class)
    fun `getPosts throws exception when api call fails`() = runTest {
        coEvery { mockApiService.getPosts() } throws RuntimeException("API Error")

        repository.getPosts()
    }
}
