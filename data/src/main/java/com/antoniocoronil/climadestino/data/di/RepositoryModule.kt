package com.antoniocoronil.climadestino.data.di

import com.antoniocoronil.climadestino.data.repository.location.LocationRepositoryImpl
import com.antoniocoronil.climadestino.data.repository.weather.WeatherRepositoryImpl
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import com.antoniocoronil.climadestino.domain.repository.weather.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    abstract fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository

    @Binds
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository
}
