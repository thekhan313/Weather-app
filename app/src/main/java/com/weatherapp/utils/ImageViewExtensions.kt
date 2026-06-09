package com.weatherapp.utils

import android.widget.ImageView
import coil.load
import com.weatherapp.R

/**
 * Loads a weather icon from OpenWeatherMap using Coil.
 * URL format: https://openweathermap.org/img/wn/{icon}@2x.png
 */
fun ImageView.loadWeatherIcon(iconCode: String?) {
    val url = if (!iconCode.isNullOrEmpty()) {
        "https://openweathermap.org/img/wn/$iconCode@2x.png"
    } else {
        null
    }

    this.load(url) {
        crossfade(true)
        placeholder(R.drawable.ic_sunny) // Fallback placeholder
        error(R.drawable.ic_sunny)       // Fallback error image
    }
}
