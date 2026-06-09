package com.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatherapp.BuildConfig
import com.weatherapp.model.DailyForecast
import com.weatherapp.model.ForecastItem
import com.weatherapp.model.HourlyForecast
import com.weatherapp.model.WeatherResponse
import com.weatherapp.repository.WeatherRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()
    private val apiKey = BuildConfig.WEATHER_API_KEY
    private val units = "metric"

    // ─── UI State ─────────────────────────────────────────────────────────────

    sealed class WeatherUiState {
        object Idle : WeatherUiState()
        object Loading : WeatherUiState()
        data class Success(val weather: WeatherResponse) : WeatherUiState()
        data class Error(val message: String) : WeatherUiState()
    }

    sealed class ForecastUiState {
        object Idle : ForecastUiState()
        object Loading : ForecastUiState()
        data class Success(val forecasts: List<DailyForecast>) : ForecastUiState()
        data class Error(val message: String) : ForecastUiState()
    }

    sealed class HourlyUiState {
        object Idle : HourlyUiState()
        object Loading : HourlyUiState()
        data class Success(val hourlyForecasts: List<HourlyForecast>) : HourlyUiState()
        data class Error(val message: String) : HourlyUiState()
    }

    // ─── LiveData ─────────────────────────────────────────────────────────────

    private val _weatherState = MutableLiveData<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: LiveData<WeatherUiState> = _weatherState

    private val _forecastState = MutableLiveData<ForecastUiState>(ForecastUiState.Idle)
    val forecastState: LiveData<ForecastUiState> = _forecastState

    private val _hourlyState = MutableLiveData<HourlyUiState>(HourlyUiState.Idle)
    val hourlyState: LiveData<HourlyUiState> = _hourlyState

    private val _currentCity = MutableLiveData<String>()
    val currentCity: LiveData<String> = _currentCity

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Search weather for a given city. Triggers both current weather and forecast.
     */
    fun searchWeather(city: String) {
        val trimmedCity = city.trim()
        if (trimmedCity.isEmpty()) return

        _currentCity.value = trimmedCity
        fetchCurrentWeather(trimmedCity)
        fetchForecast(trimmedCity)
    }

    // ─── Private Fetch Methods ────────────────────────────────────────────────

    private fun fetchCurrentWeather(city: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading

            when (val result = repository.getCurrentWeather(city, apiKey, units)) {
                is WeatherRepository.Result.Success -> {
                    _weatherState.value = WeatherUiState.Success(result.data)
                }
                is WeatherRepository.Result.Error -> {
                    _weatherState.value = WeatherUiState.Error(result.message)
                }
                is WeatherRepository.Result.Loading -> {
                    _weatherState.value = WeatherUiState.Loading
                }
            }
        }
    }

    private fun fetchForecast(city: String) {
        viewModelScope.launch {
            _forecastState.value = ForecastUiState.Loading
            _hourlyState.value = HourlyUiState.Loading

            when (val result = repository.getForecast(city, apiKey, units)) {
                is WeatherRepository.Result.Success -> {
                    val dailyForecasts = processForecastData(result.data.list)
                    _forecastState.value = ForecastUiState.Success(dailyForecasts)

                    val hourlyForecasts = processHourlyData(result.data.list)
                    _hourlyState.value = HourlyUiState.Success(hourlyForecasts)
                }
                is WeatherRepository.Result.Error -> {
                    _forecastState.value = ForecastUiState.Error(result.message)
                    _hourlyState.value = HourlyUiState.Error(result.message)
                }
                is WeatherRepository.Result.Loading -> {
                    _forecastState.value = ForecastUiState.Loading
                    _hourlyState.value = HourlyUiState.Loading
                }
            }
        }
    }

    // ─── Data Processing ──────────────────────────────────────────────────────

    /**
     * Processes a list of 3-hourly ForecastItems into daily summaries.
     * Groups by calendar date, picks the noon entry (or closest) for icon/condition,
     * and calculates min/max temp per day. Returns up to 5 days excluding today.
     */
    private fun processForecastData(items: List<ForecastItem>): List<DailyForecast> {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())       // "Monday"
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())     // "Jan 15"

        val todayCal = Calendar.getInstance()
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(todayCal.time)

        // Group all items by date string "yyyy-MM-dd"
        val grouped = items.groupBy { item ->
            item.dtTxt.substring(0, 10)   // First 10 chars = "yyyy-MM-dd"
        }

        val dailyList = mutableListOf<DailyForecast>()

        for ((dateKey, dayItems) in grouped) {
            if (dateKey == todayStr) continue   // Skip today
            if (dailyList.size >= 5) break      // Max 5 days

            // Pick the item closest to noon (12:00) for representative condition
            val representative = dayItems.minByOrNull { item ->
                val hour = item.dtTxt.substring(11, 13).toIntOrNull() ?: 0
                Math.abs(hour - 12)
            } ?: dayItems.first()

            val tempMin = dayItems.minOf { it.main.tempMin }
            val tempMax = dayItems.maxOf { it.main.tempMax }

            val date: Date = try {
                inputFormat.parse(representative.dtTxt) ?: Date()
            } catch (e: Exception) {
                Date()
            }

            val weather = representative.weather.firstOrNull()
            
            val hourlyForDay = dayItems.map { item ->
                val itemDate: Date = try {
                    inputFormat.parse(item.dtTxt) ?: Date()
                } catch (e: Exception) {
                    Date()
                }
                val timeFormat = SimpleDateFormat("h a", Locale.getDefault())
                val itemWeather = item.weather.firstOrNull()
                HourlyForecast(
                    time = timeFormat.format(itemDate),
                    date = dateFormat.format(itemDate),
                    temp = item.main.temp,
                    feelsLike = item.main.feelsLike,
                    condition = itemWeather?.main ?: "Clear",
                    description = itemWeather?.description?.replaceFirstChar { it.uppercaseChar() } ?: "Clear",
                    weatherId = itemWeather?.id ?: 800,
                    iconCode = itemWeather?.icon ?: "01d"
                )
            }

            dailyList.add(
                DailyForecast(
                    dayName = dayFormat.format(date),
                    date = dateFormat.format(date),
                    condition = weather?.main ?: "Clear",
                    description = weather?.description?.replaceFirstChar { it.uppercaseChar() } ?: "Clear",
                    tempMin = tempMin,
                    tempMax = tempMax,
                    weatherId = weather?.id ?: 800,
                    iconCode = weather?.icon ?: "01d",
                    hourlyList = hourlyForDay
                )
            )
        }

        return dailyList
    }

    /**
     * Processes a list of 3-hourly ForecastItems into hourly display entries.
     * Takes the first 8 entries (24 hours) from the API response.
     */
    private fun processHourlyData(items: List<ForecastItem>): List<HourlyForecast> {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val timeFormat = SimpleDateFormat("h a", Locale.getDefault())        // "3 PM"
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())      // "Apr 30"

        // Take first 8 entries = 24 hours of 3-hourly data
        return items.take(8).map { item ->
            val date: Date = try {
                inputFormat.parse(item.dtTxt) ?: Date()
            } catch (e: Exception) {
                Date()
            }

            val weather = item.weather.firstOrNull()
            HourlyForecast(
                time = timeFormat.format(date),
                date = dateFormat.format(date),
                temp = item.main.temp,
                feelsLike = item.main.feelsLike,
                condition = weather?.main ?: "Clear",
                description = weather?.description?.replaceFirstChar { it.uppercaseChar() } ?: "Clear",
                weatherId = weather?.id ?: 800,
                iconCode = weather?.icon ?: "01d"
            )
        }
    }

    // ─── Helper Utilities ─────────────────────────────────────────────────────

    /**
     * Format temperature double to a rounded string with °C.
     */
    fun formatTemp(temp: Double): String = "${temp.toInt()}°C"

    /**
     * Format Unix timestamp to readable date+time string.
     */
    fun formatDateTime(unixTime: Long): String {
        val sdf = SimpleDateFormat("EEE, d MMM • HH:mm", Locale.getDefault())
        return sdf.format(Date(unixTime * 1000L))
    }
}
