package com.example.sanaescencia

import com.example.sanaescencia.model.Post
import com.example.sanaescencia.repository.PostRepository
import com.example.sanaescencia.viewmodel.PostViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val mockRepository: PostRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchPosts updates postList when repository call succeeds`() = runTest {
        val expectedPosts = listOf(
            Post(userId = 1, id = 1, title = "Test Title 1", body = "Test Body 1"),
            Post(userId = 2, id = 2, title = "Test Title 2", body = "Test Body 2")
        )
        coEvery { mockRepository.getPosts() } returns expectedPosts

        val viewModel = PostViewModel(mockRepository)

        assertEquals(expectedPosts, viewModel.postList.value)
        coVerify(exactly = 1) { mockRepository.getPosts() }
    }

    @Test
    fun `fetchPosts keeps postList empty when repository throws exception`() = runTest {
        coEvery { mockRepository.getPosts() } throws RuntimeException("Network Failure")

        val viewModel = PostViewModel(mockRepository)

        assertTrue(viewModel.postList.value.isEmpty())
        coVerify(exactly = 1) { mockRepository.getPosts() }
    }
}
