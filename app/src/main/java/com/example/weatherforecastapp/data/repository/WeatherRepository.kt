package com.example.weatherforecastapp.data.repository

import com.example.weatherforecastapp.data.api.ApiNinjasService
import com.example.weatherforecastapp.data.api.OpenMeteoService
import com.example.weatherforecastapp.model.City
import com.example.weatherforecastapp.model.WeatherResponse

class WeatherRepository(
    private val cityApi: ApiNinjasService,
    private val weatherApi: OpenMeteoService
) {
    suspend fun getCityCoordinates(cityName: String): City? {
        val response = cityApi.getCoordinates(cityName)
        return response.firstOrNull()?.let {
            City(
                name = it.name,
                latitude = it.latitude,
                longitude = it.longitude
            )
        }
    }

    suspend fun getWeatherForecast(latitude: Double, longitude: Double): WeatherResponse {
        return weatherApi.getForecast(latitude, longitude)
    }
}