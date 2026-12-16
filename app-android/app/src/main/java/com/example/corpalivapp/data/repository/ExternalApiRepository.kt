package com.example.corpalivapp.data.repository

import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.dto.PostDto

class ExternalApiRepository {
    private val api = RetrofitClient.externalApi()
    suspend fun getPosts(): Result<List<PostDto>> = runCatching {
        val r = api.getPosts(5)
        if (r.isSuccessful) r.body().orEmpty() else error("No se pudo obtener API externa")
    }
}
