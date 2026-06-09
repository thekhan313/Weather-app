package com.weatherapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.weatherapp.adapter.ForecastDetailAdapter
import com.weatherapp.databinding.ActivityForecastDetailBinding
import com.weatherapp.model.DailyForecast

class ForecastDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FORECAST_LIST = "extra_forecast_list"
    }

    private lateinit var binding: ActivityForecastDetailBinding
    private lateinit var forecastAdapter: ForecastDetailAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityForecastDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadForecastData()
    }

    private fun setupRecyclerView() {
        forecastAdapter = ForecastDetailAdapter { forecast ->
            val intent = android.content.Intent(this, DayHourlyForecastActivity::class.java)
            intent.putExtra(DayHourlyForecastActivity.EXTRA_HOURLY_LIST, ArrayList(forecast.hourlyList))
            intent.putExtra(DayHourlyForecastActivity.EXTRA_DAY_NAME, forecast.dayName)
            startActivity(intent)
        }

        binding.rvFullForecast.apply {
            adapter = forecastAdapter
            layoutManager = LinearLayoutManager(this@ForecastDetailActivity)
        }
    }

    @Suppress("UNCHECKED_CAST", "DEPRECATION")
    private fun loadForecastData() {
        val forecastList = intent.getSerializableExtra(EXTRA_FORECAST_LIST) as? ArrayList<DailyForecast>
        if (!forecastList.isNullOrEmpty()) {
            forecastAdapter.submitList(forecastList)
        }
    }
}