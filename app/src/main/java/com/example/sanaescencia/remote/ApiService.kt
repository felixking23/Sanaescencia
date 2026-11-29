package com.example.sanaescencia.remote

import com.example.sanaescencia.model.Post
import retrofit2.http.GET

interface ApiService {
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
