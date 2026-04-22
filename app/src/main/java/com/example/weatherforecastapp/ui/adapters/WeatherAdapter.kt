package com.example.weatherforecastapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherforecastapp.R
import com.example.weatherforecastapp.model.WeatherResponse
import com.example.weatherforecastapp.utils.WeatherCodeMapper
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
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val ivWeatherIcon: ImageView = itemView.findViewById(R.id.ivWeatherIcon)
        private val tvWeatherDesc: TextView = itemView.findViewById(R.id.tvWeatherDesc)
        private val tvTempMin: TextView = itemView.findViewById(R.id.tvTempMin)
        private val tvTempMax: TextView = itemView.findViewById(R.id.tvTempMax)

        fun bind(weather: WeatherResponse, position: Int) {
            val date = weather.daily.time[position]
            val minTemp = weather.daily.temperature2mMin[position]
            val maxTemp = weather.daily.temperature2mMax[position]
            val weatherCode = weather.daily.weathercode[position]

            val formattedDate = formatDate(date)
            tvDay.text = formattedDate.first
            tvDate.text = formattedDate.second

            tvTempMin.text = String.format("%.0f°", minTemp)
            tvTempMax.text = String.format("%.0f°", maxTemp)

            tvWeatherDesc.text = WeatherCodeMapper.getWeatherDescription(weatherCode)
            ivWeatherIcon.setImageResource(getWeatherIcon(weatherCode))
        }

        private fun formatDate(dateString: String): Pair<String, String> {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val dayFormat = SimpleDateFormat("EEEE", Locale("ru"))
                val dateFormat = SimpleDateFormat("dd.MM", Locale.getDefault())

                val date = inputFormat.parse(dateString)
                Pair(
                    dayFormat.format(date ?: Date()),
                    dateFormat.format(date ?: Date())
                )
            } catch (e: Exception) {
                Pair(dateString, dateString)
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