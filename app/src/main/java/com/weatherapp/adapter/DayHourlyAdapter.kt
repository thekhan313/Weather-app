package com.weatherapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.weatherapp.databinding.ItemForecasteBinding
import com.weatherapp.model.HourlyForecast
import kotlin.math.roundToInt
import com.weatherapp.utils.loadWeatherIcon

class DayHourlyAdapter(
    private val onItemClick: (HourlyForecast) -> Unit
) : ListAdapter<HourlyForecast, DayHourlyAdapter.DayHourlyViewHolder>(DIFF_CALLBACK) {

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

    inner class DayHourlyViewHolder(
        private val binding: ItemForecasteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(forecast: HourlyForecast) {
            with(binding) {
                // We use time for the main text and date for the secondary text
                tvDayName.text = forecast.time
                tvDate.text = forecast.date
                tvCondition.text = forecast.description

                val maxTemp = forecast.temp.roundToInt()
                val minTemp = forecast.feelsLike.roundToInt()
                
                tvTempHigh.text = "${maxTemp}°"
                tvTempLow.text = "/${minTemp}°"

                ivWeatherIcon.loadWeatherIcon(forecast.iconCode)

                root.setOnClickListener {
                    onItemClick(forecast)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayHourlyViewHolder {
        val binding = ItemForecasteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DayHourlyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayHourlyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
