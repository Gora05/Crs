package com.example.weatherforecastapp.data.api

import com.example.weatherforecastapp.model.CityResponseItem
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/city")
    suspend fun getCoordinates(
        @Query("name") cityName: String
    ): List<CityResponseItem>
}