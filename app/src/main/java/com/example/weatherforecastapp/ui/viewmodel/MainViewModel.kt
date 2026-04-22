package com.example.weatherforecastapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherforecastapp.data.repository.WeatherRepository
import com.example.weatherforecastapp.model.City
import com.example.weatherforecastapp.model.WeatherResponse
import com.example.weatherforecastapp.utils.CityStorage
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: WeatherRepository,
    private val cityStorage: CityStorage
) : ViewModel() {

    private val _cities = MutableLiveData<List<City>>(emptyList())
    val cities: LiveData<List<City>> = _cities

    private val _selectedCity = MutableLiveData<City?>()
    val selectedCity: LiveData<City?> = _selectedCity

    private val _forecast = MutableLiveData<WeatherResponse?>()
    val forecast: LiveData<WeatherResponse?> = _forecast

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadCitiesFromStorage()
    }

    private fun loadCitiesFromStorage() {
        val savedCities = cityStorage.loadCities()
        _cities.value = savedCities
    }

    private fun saveCitiesToStorage(cities: List<City>) {
        cityStorage.saveCities(cities)
    }

    fun addCity(cityName: String) {
        if (cityName.isBlank()) {
            _error.value = "Введите название города"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val city = repository.getCityCoordinates(cityName)
                if (city != null) {
                    val currentCities = _cities.value ?: emptyList()
                    if (currentCities.none { it.name.equals(city.name, ignoreCase = true) }) {
                        val newList = currentCities + city
                        _cities.value = newList
                        saveCitiesToStorage(newList)
                    } else {
                        _error.value = "Город уже добавлен"
                    }
                } else {
                    _error.value = "Город не найден"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка сети: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectCity(city: City) {
        _selectedCity.value = city
        loadWeatherForCity(city)
    }

    private fun loadWeatherForCity(city: City) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val weather = repository.getWeatherForecast(city.latitude, city.longitude)
                _forecast.value = weather
            } catch (e: Exception) {
                _error.value = "Не удалось загрузить прогноз: ${e.message}"
                _forecast.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeCity(city: City) {
        val currentList = _cities.value ?: emptyList()
        val newList = currentList.filter { it != city }
        _cities.value = newList
        saveCitiesToStorage(newList)

        if (_selectedCity.value == city) {
            _selectedCity.value = null
            _forecast.value = null
        }
    }

    fun clearError() {
        _error.value = null
    }
}