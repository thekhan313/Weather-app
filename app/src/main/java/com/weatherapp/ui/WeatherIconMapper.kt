package com.weatherapp.ui

import androidx.annotation.DrawableRes
import com.weatherapp.R

/**
 * Maps OpenWeatherMap weather condition IDs and condition names
 * to local drawable resources.
 *
 * OWM condition codes reference:
 * https://openweathermap.org/weather-conditions
 */
object WeatherIconMapper {

    /**
     * Returns a drawable resource ID based on the OWM weather condition ID.
     *
     * @param conditionId OWM weather condition code (e.g. 800 = clear sky)
     * @param isDay       Whether it is currently daytime (affects some icons)
     */
    @DrawableRes
    fun getWeatherDrawable(conditionId: Int, isDay: Boolean = true): Int {
        return when (conditionId) {
            // Thunderstorm group: 200-232
            in 200..232 -> R.drawable.ic_thunderstorm

            // Drizzle group: 300-321
            in 300..321 -> R.drawable.ic_rain

            // Rain group: 500-531
            500 -> R.drawable.ic_rain           // light rain
            501 -> R.drawable.ic_rain           // moderate rain
            502, 503, 504 -> R.drawable.ic_rain // heavy/extreme rain
            511 -> R.drawable.ic_snow           // freezing rain
            in 520..531 -> R.drawable.ic_rain   // shower rain

            // Snow group: 600-622
            in 600..622 -> R.drawable.ic_snow

            // Atmosphere group: 701-781 (mist, smoke, haze, fog, etc.)
            in 701..781 -> R.drawable.ic_fog

            // Clear sky: 800
            800 -> if (isDay) R.drawable.ic_sunny else R.drawable.ic_sunny

            // Clouds group: 801-804
            801 -> R.drawable.ic_cloudy         // 11-25% clouds (few)
            802 -> R.drawable.ic_cloudy         // 25-50% clouds (scattered)
            803, 804 -> R.drawable.ic_cloudy    // 51-100% clouds (broken/overcast)

            else -> R.drawable.ic_default_weather
        }
    }

    /**
     * Returns a drawable resource ID based on the OWM weather condition name string.
     */
    @DrawableRes
    fun getWeatherDrawableByCondition(condition: String): Int {
        return when (condition.lowercase()) {
            "thunderstorm" -> R.drawable.ic_thunderstorm
            "drizzle", "rain" -> R.drawable.ic_rain
            "snow" -> R.drawable.ic_snow
            "mist", "smoke", "haze", "dust", "fog", "sand", "ash", "squall", "tornado" -> R.drawable.ic_fog
            "clear" -> R.drawable.ic_sunny
            "clouds" -> R.drawable.ic_cloudy
            else -> R.drawable.ic_default_weather
        }
    }

    /**
     * Returns the full URL for an OWM weather icon.
     * Can be used with Glide if you prefer remote icons.
     */
    fun getOWMIconUrl(iconCode: String): String {
        return "https://openweathermap.org/img/wn/${iconCode}@2x.png"
    }
}
