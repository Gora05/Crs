package com.example.weatherforecastapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherforecastapp.data.api.RetrofitClient
import com.example.weatherforecastapp.data.repository.WeatherRepository
import com.example.weatherforecastapp.ui.adapters.CityAdapter
import com.example.weatherforecastapp.ui.adapters.WeatherAdapter
import com.example.weatherforecastapp.ui.viewmodel.MainViewModel
import com.example.weatherforecastapp.ui.viewmodel.MainViewModelFactory
import com.example.weatherforecastapp.utils.CityStorage
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var cityAdapter: CityAdapter
    private lateinit var weatherAdapter: WeatherAdapter

    private lateinit var etCityName: EditText
    private lateinit var btnAddCity: Button
    private lateinit var rvCities: RecyclerView
    private lateinit var rvForecast: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvForecastTitle: TextView
    private lateinit var tvNoCitySelected: TextView
    private lateinit var tvSelectedCity: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initViews()
        setupViewModel()
        setupRecyclerViews()
        setupObservers()
        setupAddButton()
    }

    private fun initViews() {
        etCityName = findViewById(R.id.etCityName)
        btnAddCity = findViewById(R.id.btnAddCity)
        rvCities = findViewById(R.id.rvCities)
        rvForecast = findViewById(R.id.rvForecast)
        progressBar = findViewById(R.id.progressBar)
        tvForecastTitle = findViewById(R.id.tvForecastTitle)
        tvNoCitySelected = findViewById(R.id.tvNoCitySelected)
        tvSelectedCity = findViewById(R.id.tvSelectedCity)
    }

    private fun setupViewModel() {
        val repository = WeatherRepository(
            RetrofitClient.ninjasService,
            RetrofitClient.openMeteoService
        )
        val cityStorage = CityStorage(applicationContext)

        viewModel = ViewModelProvider(
            this,
            MainViewModelFactory(repository, cityStorage)
        )[MainViewModel::class.java]
    }

    private fun setupRecyclerViews() {
        cityAdapter = CityAdapter(
            cities = emptyList(),
            onCityClick = { city ->
                viewModel.selectCity(city)
            },
            onDeleteClick = { city ->
                viewModel.removeCity(city)
                showSnackbar("Город ${city.name} удалён")
            }
        )
        rvCities.layoutManager = LinearLayoutManager(this)
        rvCities.adapter = cityAdapter

        weatherAdapter = WeatherAdapter(null)
        rvForecast.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvForecast.adapter = weatherAdapter
    }

    private fun setupObservers() {
        viewModel.cities.observe(this) { cities ->
            cityAdapter.updateCities(cities)
            if (cities.isEmpty()) {
                tvForecastTitle.visibility = View.GONE
                rvForecast.visibility = View.GONE
                tvNoCitySelected.visibility = View.VISIBLE
                tvSelectedCity.visibility = View.GONE
            }
        }

        viewModel.forecast.observe(this) { forecast ->
            if (forecast != null) {
                weatherAdapter.updateForecast(forecast)
                tvForecastTitle.visibility = View.VISIBLE
                rvForecast.visibility = View.VISIBLE
                tvNoCitySelected.visibility = View.GONE
            } else {
                tvForecastTitle.visibility = View.GONE
                rvForecast.visibility = View.GONE
                if (viewModel.cities.value.isNullOrEmpty().not()) {
                    tvNoCitySelected.visibility = View.VISIBLE
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                showSnackbar(it)
                viewModel.clearError()
            }
        }

        viewModel.selectedCity.observe(this) { selectedCity ->
            cityAdapter.setSelectedCity(selectedCity)
            if (selectedCity != null) {
                tvSelectedCity.text = "Прогноз для города: ${selectedCity.name}"
                tvSelectedCity.visibility = View.VISIBLE
            } else {
                tvSelectedCity.visibility = View.GONE
            }
        }
    }

    private fun setupAddButton() {
        btnAddCity.setOnClickListener {
            val cityName = etCityName.text.toString().trim()
            if (cityName.isNotEmpty()) {
                viewModel.addCity(cityName)
                etCityName.text.clear()
            } else {
                showSnackbar("Введите название города")
            }
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show()
    }
}