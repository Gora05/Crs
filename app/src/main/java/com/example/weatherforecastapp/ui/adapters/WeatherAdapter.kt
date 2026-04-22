package com.example.weatherforecastapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherforecastapp.R
import com.example.weatherforecastapp.model.WeatherResponse
import java.text.SimpleDateFormat
import java.util.*

class WeatherAdapter(
    private var weatherResponse: WeatherResponse?
) : RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weather_day, parent, false)
        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        weatherResponse?.let { holder.bind(it, position) }
    }

    override fun getItemCount(): Int = weatherResponse?.daily?.time?.size ?: 0

    fun updateForecast(newForecast: WeatherResponse?) {
        weatherResponse = newForecast
        notifyDataSetChanged()
    }

    class WeatherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDay: TextView = itemView.findViewById(R.id.tvDay)
        private val ivWeatherIcon: ImageView = itemView.findViewById(R.id.ivWeatherIcon)
        private val tvTemp: TextView = itemView.findViewById(R.id.tvTemp)

        fun bind(weather: WeatherResponse, position: Int) {
            val date = weather.daily.time[position]
            val minTemp = weather.daily.temperature2mMin[position]
            val maxTemp = weather.daily.temperature2mMax[position]
            val weatherCode = weather.daily.weathercode[position]

            tvDay.text = formatDate(date)
            tvTemp.text = String.format("%.0f° / %.0f°", minTemp, maxTemp)
            ivWeatherIcon.setImageResource(getWeatherIcon(weatherCode))
        }

        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("E\ndd.MM", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }

        private fun getWeatherIcon(code: Int): Int {
            return when (code) {
                0 -> R.drawable.ic_sunny
                1, 2, 3 -> R.drawable.ic_cloudy
                45, 48 -> R.drawable.ic_fog
                51, 53, 55, 61, 63, 65, 80, 81, 82 -> R.drawable.ic_rain
                71, 73, 75 -> R.drawable.ic_snow
                95, 96, 99 -> R.drawable.ic_thunderstorm
                else -> R.drawable.ic_unknown
            }
        }
    }
}