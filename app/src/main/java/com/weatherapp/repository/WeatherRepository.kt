package com.weatherapp.repository

import com.weatherapp.model.ForecastResponse
import com.weatherapp.model.WeatherResponse
import com.weatherapp.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * Repository acts as the single source of truth for weather data.
 * It abstracts the data sources from the ViewModel.
 */
class WeatherRepository {

    private val api = RetrofitInstance.api

    /**
     * Sealed class to represent different states of a network call result.
     */
    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String, val code: Int? = null) : Result<Nothing>()
        object Loading : Result<Nothing>()
    }

    /**
     * Fetch current weather for a city.
     */
    suspend fun getCurrentWeather(
        city: String,
        apiKey: String,
        units: String = "metric"
    ): Result<WeatherResponse> = withContext(Dispatchers.IO) {
        try {
            val response: Response<WeatherResponse> = api.getCurrentWeather(city, apiKey, units)
            handleResponse(response)
        } catch (e: Exception) {
            Result.Error(parseException(e))
        }
    }

    /**
     * Fetch 5-day forecast for a city.
     */
    suspend fun getForecast(
        city: String,
        apiKey: String,
        units: String = "metric"
    ): Result<ForecastResponse> = withContext(Dispatchers.IO) {
        try {
            val response: Response<ForecastResponse> = api.getForecast(city, apiKey, units)
            handleResponse(response)
        } catch (e: Exception) {
            Result.Error(parseException(e))
        }
    }

    /**
     * Generic handler for Retrofit responses.
     */
    private fun <T> handleResponse(response: Response<T>): Result<T> {
        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.Success(body)
            } else {
                Result.Error("Empty response from server", response.code())
            }
        } else {
            val errorMessage = when (response.code()) {
                401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                404 -> "City not found. Please check the city name and try again."
                429 -> "Too many requests. Please wait a moment before trying again."
                500, 502, 503 -> "Server error. Please try again later."
                else -> "Error ${response.code()}: ${response.message()}"
            }
            Result.Error(errorMessage, response.code())
        }
    }

    /**
     * Map exceptions to human-readable messages.
     */
    private fun parseException(e: Exception): String {
        return when (e) {
            is java.net.UnknownHostException -> "No internet connection. Please check your network."
            is java.net.SocketTimeoutException -> "Request timed out. Please try again."
            is java.net.ConnectException -> "Cannot connect to server. Please check your connection."
            is com.google.gson.JsonSyntaxException -> "Unexpected response format. Please try again."
            else -> e.localizedMessage ?: "An unexpected error occurred."
        }
    }
}
