package com.example.weatherforecastapp.model

import com.google.gson.annotations.SerializedName

data class CityResponseItem(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String
)