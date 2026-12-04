package com.example.corpalivapp.data.remote

import android.content.Context
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.api.ExternalApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // En el emulador se usa adb reverse tcp:9090 tcp:9090 para que
    // 127.0.0.1:9090 llegue al backend que corre en el PC.
    // Alternativa en emulador: http://10.0.2.2:9090/
    // Para un telefono fisico en la misma red: usar la IP LAN del PC.
    const val BASE_URL = "http://127.0.0.1:9090/"
    const val EXTERNAL_URL = "https://jsonplaceholder.typicode.com/"

    @Volatile private var retrofit: Retrofit? = null
    @Volatile private var externalRetrofit: Retrofit? = null

    fun api(context: Context): ApiService = getRetrofit(context).create(ApiService::class.java)
    fun externalApi(): ExternalApiService = getExternalRetrofit().create(ExternalApiService::class.java)

    private fun getRetrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            retrofit ?: buildRetrofit(context.applicationContext).also { retrofit = it }
        }
    }

    private fun getExternalRetrofit(): Retrofit {
        return externalRetrofit ?: synchronized(this) {
            externalRetrofit ?: Retrofit.Builder()
                .baseUrl(EXTERNAL_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(OkHttpClient.Builder().addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }).build())
                .build().also { externalRetrofit = it }
        }
    }

    private fun buildRetrofit(context: Context): Retrofit {
        val tokenStore = TokenStore(context)
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                tokenStore.getAccessToken()?.let { req.addHeader("Authorization", "Bearer $it") }
                chain.proceed(req.build())
            }
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder().baseUrl(BASE_URL).client(client).addConverterFactory(GsonConverterFactory.create()).build()
    }
}
