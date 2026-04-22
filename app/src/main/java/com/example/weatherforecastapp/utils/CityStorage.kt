package com.example.weatherforecastapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.weatherforecastapp.model.City
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CityStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("weather_app", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val citiesKey = "cities_list"

    fun saveCities(cities: List<City>) {
        val json = gson.toJson(cities)
        prefs.edit().putString(citiesKey, json).apply()
    }

    fun loadCities(): List<City> {
        val json = prefs.getString(citiesKey, null) ?: return emptyList()
        val type = object : TypeToken<List<City>>() {}.type
        return gson.fromJson(json, type)
    }
}