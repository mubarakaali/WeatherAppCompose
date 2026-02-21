package com.peaksoft.weatherapp.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.peaksoft.weatherapp.data.mappers.toWeatherInfo
import com.peaksoft.weatherapp.data.remote.WeatherApi
import com.peaksoft.weatherapp.data.remote.WeatherDto
import com.peaksoft.weatherapp.domain.repository.WeatherRepository
import com.peaksoft.weatherapp.domain.utils.Resource
import com.peaksoft.weatherapp.domain.weather.WeatherInfo
import javax.inject.Inject

class WeatherRepositoryImp @Inject constructor(
    private val weatherApi: WeatherApi

):WeatherRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getWeatherData(lat: Double, long: Double): Resource<WeatherInfo> {
        return try {
            Resource.Success(
                data = weatherApi.getWeatherData(lat,long).toWeatherInfo()
            )
        }catch (e:Exception){
            Resource.Error(message = e.message?:"Sorry for inconvenience", data = null)
        }
        }
    }