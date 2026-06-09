package com.weatherapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.weatherapp.databinding.ItemForecastBinding
import com.weatherapp.model.DailyForecast
import com.weatherapp.ui.WeatherIconMapper
import kotlin.math.roundToInt


class ForecastAdapter(
    private val onItemClick: (DailyForecast) -> Unit
) : ListAdapter<DailyForecast, ForecastAdapter.ForecastViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DailyForecast>() {
            override fun areItemsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
                return oldItem.dayName == newItem.dayName && oldItem.date == newItem.date
            }

            override fun areContentsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
                return oldItem == newItem
            }
        }
    }

    inner class ForecastViewHolder(
        private val binding: ItemForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(forecast: DailyForecast) {
            with(binding) {

                tvDayName.text = forecast.dayName.take(3).uppercase()
                tvDate.text = forecast.date
                tvCondition.text = forecast.description

                val maxTemp = forecast.tempMax.roundToInt()
                val minTemp = forecast.tempMin.roundToInt()
                tvTempHigh.text = "${maxTemp}°"
                tvTempLow.text = "${minTemp}°"

                val iconRes = WeatherIconMapper.getWeatherDrawable(
                    conditionId = forecast.weatherId,
                    isDay = true
                )
                ivWeatherIcon.setImageResource(iconRes)

                // ⭐ THIS IS WHAT YOU MISSED (CLICK HANDLER)
                root.setOnClickListener {
                    onItemClick(forecast)
                }
            }
        }}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val binding = ItemForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
