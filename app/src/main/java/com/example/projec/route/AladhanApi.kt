package com.example.projec.route

import com.example.projec.model.PrayerTimeResponse
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface AladhanApi {
    @GET("timingsByCity")
    fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int = 11
    ): Call<PrayerTimeResponse>

    companion object {
        fun create(): AladhanApi {
            return Retrofit.Builder()
                .baseUrl("https://api.aladhan.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AladhanApi::class.java)
        }
    }
}
