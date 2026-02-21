package com.peaksoft.weatherapp.domain.weather_state

import com.peaksoft.weatherapp.domain.weather.WeatherInfo

data class WeatherState(
    val weatherInfo: WeatherInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val address: String? = null
)
