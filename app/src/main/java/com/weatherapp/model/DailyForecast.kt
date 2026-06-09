package com.weatherapp.model

import java.io.Serializable

/**
 * Processed daily forecast data for display in the RecyclerView.
 * This is derived from the raw ForecastItem list returned by the API.
 */
data class DailyForecast(
    val dayName: String,         // e.g. "Monday", "Tuesday"
    val date: String,            // e.g. "Jan 15"
    val condition: String,       // e.g. "Cloudy", "Rain"
    val description: String,     // e.g. "light rain"
    val tempMin: Double,         // Min temperature for the day
    val tempMax: Double,         // Max temperature for the day
    val weatherId: Int,          // OWM weather condition ID for icon mapping
    val iconCode: String,        // OWM icon code e.g. "01d", "02n"
    val hourlyList: List<HourlyForecast> = emptyList() // Hourly forecast for this day
) : Serializable
