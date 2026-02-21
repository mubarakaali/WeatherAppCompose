package com.peaksoft.weatherapp.di

import com.peaksoft.weatherapp.data.repository.WeatherRepositoryImp
import com.peaksoft.weatherapp.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Singleton
    @Binds
    abstract fun providesWeatherRepository(weatherRepositoryImp: WeatherRepositoryImp):WeatherRepository
}