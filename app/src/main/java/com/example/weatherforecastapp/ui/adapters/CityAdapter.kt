package com.example.weatherforecastapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherforecastapp.R
import com.example.weatherforecastapp.model.City

class CityAdapter(
    private var cities: List<City>,
    private val onCityClick: (City) -> Unit,
    private val onDeleteClick: (City) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    private var selectedCity: City? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        holder.bind(city, onCityClick, onDeleteClick, selectedCity)
    }

    override fun getItemCount(): Int = cities.size

    fun updateCities(newCities: List<City>) {
        cities = newCities
        notifyDataSetChanged()
    }

    fun setSelectedCity(city: City?) {
        selectedCity = city
        notifyDataSetChanged()
    }

    class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCityName: TextView = itemView.findViewById(R.id.tvCityName)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteCity)

        fun bind(city: City, onCityClick: (City) -> Unit, onDeleteClick: (City) -> Unit, selectedCity: City?) {
            tvCityName.text = city.name

            if (selectedCity == city) {
                itemView.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, android.R.color.darker_gray)
                )
            } else {
                itemView.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, android.R.color.transparent)
                )
            }

            itemView.setOnClickListener { onCityClick(city) }
            btnDelete.setOnClickListener { onDeleteClick(city) }
        }
    }
}