package com.example.corpalivapp.data.remote.api

import com.example.corpalivapp.data.remote.dto.PostDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ExternalApiService {
    @GET("posts")
    suspend fun getPosts(@Query("_limit") limit: Int = 5): Response<List<PostDto>>
}