package com.example.weatherforecastapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.weatherforecastapp.data.repository.WeatherRepository
import com.example.weatherforecastapp.utils.CityStorage

class MainViewModelFactory(
    private val repository: WeatherRepository,
    private val cityStorage: CityStorage
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, cityStorage) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}