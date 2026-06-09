package com.weatherapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.weatherapp.databinding.ItemForecasteBinding
import com.weatherapp.model.DailyForecast
import com.weatherapp.ui.WeatherIconMapper
import kotlin.math.roundToInt
import com.weatherapp.utils.loadWeatherIcon


class ForecastDetailAdapter(
    private val onItemClick: (DailyForecast) -> Unit
) : ListAdapter<DailyForecast, ForecastDetailAdapter.ForecastDetailViewHolder>(DIFF_CALLBACK) {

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

    inner class ForecastDetailViewHolder(
        private val binding: ItemForecasteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(forecast: DailyForecast) {
            with(binding) {

                tvDayName.text = forecast.dayName.take(3).uppercase()
                tvDate.text = forecast.date
                tvCondition.text = forecast.description

                val maxTemp = forecast.tempMax.roundToInt()
                val minTemp = forecast.tempMin.roundToInt()
                tvTempHigh.text = "${maxTemp}°"
                tvTempLow.text = "/${minTemp}°"

                ivWeatherIcon.loadWeatherIcon(forecast.iconCode)

                root.setOnClickListener {
                    onItemClick(forecast)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastDetailViewHolder {
        val binding = ItemForecasteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ForecastDetailViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForecastDetailViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
