package com.peaksoft.weatherapp.domain.repository

import com.peaksoft.weatherapp.domain.utils.Resource
import com.peaksoft.weatherapp.domain.weather.WeatherInfo

interface WeatherRepository {
    suspend fun getWeatherData(lat:Double,long:Double):Resource<WeatherInfo>
}