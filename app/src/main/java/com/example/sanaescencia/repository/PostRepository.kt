package com.example.sanaescencia.repository

import com.example.sanaescencia.model.Post
import com.example.sanaescencia.remote.RetrofitInstance

class PostRepository {
    suspend fun getPosts(): List<Post> {
        return RetrofitInstance.api.getPosts()
    }
}
