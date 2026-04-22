package com.example.weatherforecastapp.model

import com.google.gson.annotations.SerializedName

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double
)