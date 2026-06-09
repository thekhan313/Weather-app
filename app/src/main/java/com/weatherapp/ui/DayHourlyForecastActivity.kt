package com.weatherapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.weatherapp.adapter.DayHourlyAdapter
import com.weatherapp.databinding.ActivityDayHourlyForecastBinding
import com.weatherapp.model.HourlyForecast

class DayHourlyForecastActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HOURLY_LIST = "extra_hourly_list"
        const val EXTRA_DAY_NAME = "extra_day_name"
    }

    private lateinit var binding: ActivityDayHourlyForecastBinding
    private lateinit var hourlyAdapter: DayHourlyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDayHourlyForecastBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dayName = intent.getStringExtra(EXTRA_DAY_NAME) ?: "Hourly Forecast"
        binding.tvDayTitle.text = "$dayName Hourly Forecast"

        setupRecyclerView()
        loadData()
    }

    private fun setupRecyclerView() {
        hourlyAdapter = DayHourlyAdapter { }
        binding.rvHourlyForecast.apply {
            adapter = hourlyAdapter
            layoutManager = LinearLayoutManager(this@DayHourlyForecastActivity)
        }
    }

    @Suppress("UNCHECKED_CAST", "DEPRECATION")
    private fun loadData() {
        val hourlyList = intent.getSerializableExtra(EXTRA_HOURLY_LIST) as? ArrayList<HourlyForecast>
        if (!hourlyList.isNullOrEmpty()) {
            hourlyAdapter.submitList(hourlyList)
        }
    }
}
