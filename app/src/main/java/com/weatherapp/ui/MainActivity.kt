package com.weatherapp.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.weatherapp.R
import com.weatherapp.adapter.HourlyForecastAdapter
import com.weatherapp.model.DailyForecast
import com.weatherapp.databinding.ActivityMainBinding
import com.weatherapp.model.WeatherResponse
import com.weatherapp.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.jvm.java
import kotlin.math.roundToInt
import com.weatherapp.utils.loadWeatherIcon

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()
    private lateinit var hourlyAdapter: HourlyForecastAdapter
    private var dailyForecasts: List<DailyForecast> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        

        setupRecyclerView()
        setupSearchBar()
        observeViewModel()

        // Load a default city on launch
        viewModel.searchWeather("RawalPindi")
    }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        hourlyAdapter = HourlyForecastAdapter { _ ->
            // 👉 Open detail screen with the full daily forecast list
            if (dailyForecasts.isNotEmpty()) {
                val intent = Intent(this, ForecastDetailActivity::class.java)
                intent.putExtra(
                    ForecastDetailActivity.EXTRA_FORECAST_LIST,
                    ArrayList(dailyForecasts)
                )
                startActivity(intent)
            }
        }
        binding.rvForecast.apply {
            adapter = hourlyAdapter
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }
    }

    private fun setupSearchBar() {
        // Search on keyboard Done/Search action
        binding.etSearch.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                performSearch(textView.text.toString())
                true
            } else {
                false
            }
        }

        // Search button click
        binding.btnSearch.setOnClickListener {
            performSearch(binding.etSearch.text.toString())
        }
    }

    private fun performSearch(query: String) {
        val city = query.trim()
        if (city.isEmpty()) {
            binding.etSearch.error = "Please enter a city name"
            return
        }
        hideKeyboard()
        viewModel.searchWeather(city)
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.weatherState.observe(this) { state ->
            when (state) {
                is WeatherViewModel.WeatherUiState.Idle -> Unit
                is WeatherViewModel.WeatherUiState.Loading -> showWeatherLoading()
                is WeatherViewModel.WeatherUiState.Success -> {
                    hideWeatherLoading()
                    populateWeatherCard(state.weather)
                }
                is WeatherViewModel.WeatherUiState.Error -> {
                    hideWeatherLoading()
                    showError(state.message)
                }
            }
        }

        viewModel.forecastState.observe(this) { state ->
            when (state) {
                is WeatherViewModel.ForecastUiState.Success -> {
                    // Cache the daily forecasts for the detail screen
                    dailyForecasts = state.forecasts
                }
                else -> Unit
            }
        }

        viewModel.hourlyState.observe(this) { state ->
            when (state) {
                is WeatherViewModel.HourlyUiState.Idle -> Unit
                is WeatherViewModel.HourlyUiState.Loading -> showForecastLoading()
                is WeatherViewModel.HourlyUiState.Success -> {
                    hideForecastLoading()
                    hourlyAdapter.submitList(state.hourlyForecasts)
                    animateForecastIn()
                }
                is WeatherViewModel.HourlyUiState.Error -> {
                    hideForecastLoading()
                }
            }
        }
    }

    // ─── UI Population ────────────────────────────────────────────────────────

    private fun populateWeatherCard(weather: WeatherResponse) {
        with(binding) {
            // City & Country
            tvCityName.text = buildString {
                append(weather.name)
                if (weather.sys.country.isNotEmpty()) append(", ${weather.sys.country}")
            }

            // Date & Time (current device time)
            val sdf = SimpleDateFormat("EEE, d MMM • HH:mm", Locale.getDefault())
            tvDateTime.text = sdf.format(Date())

            // Temperature
            tvTemperature.text = "${weather.main.temp.roundToInt()}°C"

            // Feels like
            tvFeelsLike.text = "Feels like ${weather.main.feelsLike.roundToInt()}°C"

            // Condition
            val condition = weather.weather.firstOrNull()?.main ?: "Clear"
            val description = weather.weather.firstOrNull()?.description
                ?.replaceFirstChar { it.uppercaseChar() } ?: "Clear sky"
            tvCondition.text = description

            // Humidity & Wind
            tvHumidity.text = "${weather.main.humidity}%"
            tvWindSpeed.text = "${weather.wind.speed.roundToInt()} m/s"

            // High / Low temps
            tvTempHigh.text = "${weather.main.tempMax.roundToInt()}°"
            tvTempLow.text = "${weather.main.tempMin.roundToInt()}°"

            // Weather icon — load with Coil
            val iconCode = weather.weather.firstOrNull()?.icon
            ivWeatherIcon.loadWeatherIcon(iconCode)

            // Dynamic background gradient based on condition
            applyWeatherTheme(condition)

            // Animate card in
            val fadeIn = AnimationUtils.loadAnimation(this@MainActivity, android.R.anim.fade_in)
            cardWeather.startAnimation(fadeIn)
            cardWeather.visibility = View.VISIBLE
        }
    }

    private fun applyWeatherTheme(condition: String) {
        val bgRes = when (condition.lowercase()) {
            "clear" -> R.drawable.bg_clear
            "clouds" -> R.drawable.bg_cloudy
            "rain", "drizzle" -> R.drawable.bg_rainy
            "thunderstorm" -> R.drawable.bg_storm
            "snow" -> R.drawable.bg_snow
            "mist", "fog", "haze", "smoke", "dust", "sand", "ash" -> R.drawable.bg_fog
            else -> R.drawable.bg_clear
        }
        binding.cardWeather.background = ContextCompat.getDrawable(this, bgRes)
    }

    // ─── Loading States ───────────────────────────────────────────────────────

    private fun showWeatherLoading() {
        binding.apply {
            progressWeather.visibility = View.VISIBLE
            cardWeather.visibility = View.INVISIBLE
            tvError.visibility = View.GONE
        }
    }

    private fun hideWeatherLoading() {
        binding.progressWeather.visibility = View.GONE
    }

    private fun showForecastLoading() {
        binding.apply {
            progressForecast.visibility = View.VISIBLE
            rvForecast.visibility = View.INVISIBLE
        }
    }

    private fun hideForecastLoading() {
        binding.apply {
            progressForecast.visibility = View.GONE
            rvForecast.visibility = View.VISIBLE
        }
    }

    private fun showError(message: String) {
        binding.apply {
            tvError.text = message
            tvError.visibility = View.VISIBLE
            cardWeather.visibility = View.INVISIBLE
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    // ─── Animations ───────────────────────────────────────────────────────────

    private fun animateForecastIn() {
        val slideIn = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        binding.rvForecast.startAnimation(slideIn)
    }

    // ─── Keyboard ─────────────────────────────────────────────────────────────

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        binding.etSearch.clearFocus()
    }
}
