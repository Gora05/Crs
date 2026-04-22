package com.example.weatherforecastapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherforecastapp.R
import com.example.weatherforecastapp.model.City

class CityAdapter(
    private val cities: List<City>,
    private val onCityClick: (City) -> Unit,
    private val onDeleteClick: (City) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val city = cities[position]
        holder.bind(city, onCityClick, onDeleteClick)
    }

    override fun getItemCount(): Int = cities.size

    class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCityName: TextView = itemView.findViewById(R.id.tvCityName)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteCity)

        fun bind(city: City, onCityClick: (City) -> Unit, onDeleteClick: (City) -> Unit) {
            tvCityName.text = city.name

            itemView.setOnClickListener { onCityClick(city) }
            btnDelete.setOnClickListener { onDeleteClick(city) }
        }
    }
}