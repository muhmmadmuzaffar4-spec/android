package com.example.projec.route

import com.example.projec.BuildConfig
import com.example.projec.helpar.sessionmanager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val client: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val token = sessionmanager.currentToken()

                val request = if (!token.isNullOrBlank()) {
                    original.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .header("Accept", "application/json")
                        .build()
                } else {
                    original.newBuilder()
                        .header("Accept", "application/json")
                        .build()
                }

                chain.proceed(request)
            }

        if (BuildConfig.ENABLE_HTTP_LOGGING) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(logging)
        }

        builder.build()
    }

    val instance: RouteConfig by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(ApiConfig.apiBaseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        retrofit.create(RouteConfig::class.java)
    }
}
