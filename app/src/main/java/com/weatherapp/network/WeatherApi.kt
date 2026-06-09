package com.weatherapp.network

import com.weatherapp.model.ForecastResponse
import com.weatherapp.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    /**
     * Fetch current weather for a city by name.
     * @param city City name (e.g. "London", "New York")
     * @param apiKey Your OpenWeatherMap API key
     * @param units Temperature unit: "metric" (Celsius), "imperial" (Fahrenheit), "standard" (Kelvin)
     */
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>

    /**
     * Fetch 5-day / 3-hour forecast for a city by name.
     * Returns 40 data points (8 per day × 5 days).
     */
    @GET("forecast")
    suspend fun getForecast(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 40
    ): Response<ForecastResponse>


    /**
     * Fetch current weather by geographic coordinates.
     */
    @GET("weather")
    suspend fun getCurrentWeatherByCoords(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>

    /**
     * Fetch forecast by geographic coordinates.
     */
    @GET("forecast")
    suspend fun getForecastByCoords(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 40
    ): Response<ForecastResponse>
}
