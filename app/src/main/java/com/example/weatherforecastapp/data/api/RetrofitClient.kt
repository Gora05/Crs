package com.example.weatherforecastapp.data.api

import com.example.weatherforecastapp.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val NINJAS_BASE_URL = "https://api.api-ninjas.com/"
    private const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val ninjasClient: OkHttpClient = okHttpClient.newBuilder()
        .addInterceptor { chain ->
            val original = chain.request()
            val request = original.newBuilder()
                .header("X-Api-Key", BuildConfig.API_NINJAS_KEY)
                .method(original.method, original.body)
                .build()
            chain.proceed(request)
        }
        .build()

    val ninjasService: ApiNinjasService by lazy {
        Retrofit.Builder()
            .baseUrl(NINJAS_BASE_URL)
            .client(ninjasClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiNinjasService::class.java)
    }

    val openMeteoService: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl(OPEN_METEO_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }
}