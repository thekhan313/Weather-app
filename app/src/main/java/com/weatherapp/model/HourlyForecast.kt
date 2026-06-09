package com.weatherapp.model

import java.io.Serializable

/**
 * Processed hourly forecast data for display in the horizontal RecyclerView on MainActivity.
 * Each entry represents a 3-hour slot from the API (up to 8 entries = 24 hours).
 */
data class HourlyForecast(
    val time: String,            // e.g. "3 PM", "6 PM"
    val date: String,            // e.g. "Apr 30"
    val temp: Double,            // Temperature for this slot
    val feelsLike: Double,       // Feels-like temperature
    val condition: String,       // e.g. "Cloudy", "Rain"
    val description: String,     // e.g. "light rain"
    val weatherId: Int,          // OWM weather condition ID for icon mapping
    val iconCode: String         // OWM icon code e.g. "01d", "02n"
) : Serializable
