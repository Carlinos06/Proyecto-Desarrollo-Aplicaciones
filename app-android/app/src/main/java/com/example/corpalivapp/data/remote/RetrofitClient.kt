package com.example.corpalivapp.data.remote

import android.content.Context
import com.example.corpalivapp.BuildConfig
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.api.ExternalApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Se toma de BuildConfig para no dejar la IP fija en el codigo.
    // Emulador: http://10.0.2.2:9090/  |  Telefono: http://IP_DEL_PC:9090/
    val BASE_URL: String get() = BuildConfig.BASE_URL
    val EXTERNAL_URL: String get() = BuildConfig.EXTERNAL_URL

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
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(
                            HttpLoggingInterceptor().apply {
                                level = if (BuildConfig.DEBUG) {
                                    HttpLoggingInterceptor.Level.BASIC
                                } else {
                                    HttpLoggingInterceptor.Level.NONE
                                }
                            }
                        )
                        .build()
                )
                .build().also { externalRetrofit = it }
        }
    }

    private fun buildRetrofit(context: Context): Retrofit {
        val tokenStore = TokenStore(context)
        val logging = HttpLoggingInterceptor().apply {
            // En release no se registran cuerpos: podrian contener tokens.
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.BASIC
            }
        }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                tokenStore.getAccessToken()?.let { req.addHeader("Authorization", "Bearer $it") }
                chain.proceed(req.build())
            }
            .addInterceptor(logging)
            .authenticator(TokenRefreshAuthenticator(tokenStore))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
