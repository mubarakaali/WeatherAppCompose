package com.peaksoft.weatherapp.presentation

import android.app.Application
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peaksoft.weatherapp.domain.location.LocationTracker
import com.peaksoft.weatherapp.domain.repository.WeatherRepository
import com.peaksoft.weatherapp.domain.utils.Resource
import com.peaksoft.weatherapp.domain.weather_state.WeatherState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val locationTracker: LocationTracker,
    private val application: Application
) : ViewModel() {

    var state by mutableStateOf(WeatherState())
    private set


    fun loadWeatherInfo() {
        viewModelScope.launch {
            state = state.copy(
                isLoading = true,
                error = null
            )
            locationTracker.getCurrentLocation()?.let { location ->
                getWeatherData(location)
                fetchAddress(location)
            } ?: kotlin.run {
                state = state.copy(
                    weatherInfo = null,
                    isLoading = false,
                    error = "Please Enable Your Location first"
                )
            }
        }
    }

    private suspend fun getWeatherData(location: Location) {
        when (val result = weatherRepository.getWeatherData(location.latitude, location.longitude)) {
            is Resource.Success -> {
                state = state.copy(
                    weatherInfo = result.data,
                    isLoading = false,
                    error = null
                )
                Log.d("jejeje", "getWeatherData: Success ${state.weatherInfo?.currentWeatherData}")
            }
            is Resource.Error -> {
                Log.d("jejeje", "getWeatherData:Error ${result.data}")

                state = state.copy(
                    weatherInfo = null,
                    isLoading = false,
                    error = result.message
                )
            }
        }
    }

    private fun fetchAddress(location: Location) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(application, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                        val address = addresses.firstOrNull()
                        val cityName = address?.locality ?: address?.subAdminArea ?: "Unknown"
                        viewModelScope.launch {
                            state = state.copy(address = cityName)
                        }
                    }
                } else {
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    val address = addresses?.firstOrNull()
                    val cityName = address?.locality ?: address?.subAdminArea ?: "Unknown"
                    withContext(Dispatchers.Main) {
                        state = state.copy(address = cityName)
                    }
                }
            } catch (e: Exception) {
                Log.e("WeatherViewModel", "fetchAddress: ${e.message}")
            }
        }
    }
}
