package com.weatherapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.weatherapp.databinding.ItemForecastBinding
import com.weatherapp.model.HourlyForecast
import com.weatherapp.ui.WeatherIconMapper
import kotlin.math.roundToInt
import com.weatherapp.utils.loadWeatherIcon


class HourlyForecastAdapter(
    private val onItemClick: (HourlyForecast) -> Unit
) : ListAdapter<HourlyForecast, HourlyForecastAdapter.HourlyViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<HourlyForecast>() {
            override fun areItemsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
                return oldItem.time == newItem.time && oldItem.date == newItem.date
            }

            override fun areContentsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
                return oldItem == newItem
            }
        }
    }

    inner class HourlyViewHolder(
        private val binding: ItemForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(forecast: HourlyForecast) {
            with(binding) {

                tvDayName.text = forecast.time
                tvDate.text = forecast.date
                tvCondition.text = forecast.description

                tvTempHigh.text = "${forecast.temp.roundToInt()}°"
                tvTempLow.text = "${forecast.feelsLike.roundToInt()}°"

                ivWeatherIcon.loadWeatherIcon(forecast.iconCode)

                root.setOnClickListener {
                    onItemClick(forecast)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder {
        val binding = ItemForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HourlyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
