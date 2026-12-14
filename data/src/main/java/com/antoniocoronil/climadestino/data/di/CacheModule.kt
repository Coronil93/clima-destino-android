package com.antoniocoronil.climadestino.data.di

import com.antoniocoronil.climadestino.data.cache.ElapsedRealtimeTimeSource
import com.antoniocoronil.climadestino.data.cache.MemoryCache
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.model.weather.CurrentWeather
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

@Module
@InstallIn(SingletonComponent::class)
internal object CacheModule {

    private val CACHE_MAX_AGE = 3.minutes
    private const val SEARCH_CACHE_SIZE = 60
    private const val LOCATION_CACHE_SIZE = 1200
    private const val WEATHER_CACHE_SIZE = 40

    @Provides
    @Singleton
    fun provideTimeSource(): TimeSource = ElapsedRealtimeTimeSource

    @Provides
    @Singleton
    fun provideSearchCache(timeSource: TimeSource): MemoryCache<String, List<Location>> =
        MemoryCache(
            maxEntries = SEARCH_CACHE_SIZE,
            maxAge = CACHE_MAX_AGE,
            timeSource = timeSource,
        )

    @Provides
    @Singleton
    fun provideLocationCache(timeSource: TimeSource): MemoryCache<Long, Location> =
        MemoryCache(
            maxEntries = LOCATION_CACHE_SIZE,
            maxAge = CACHE_MAX_AGE,
            timeSource = timeSource,
        )

    @Provides
    @Singleton
    fun provideWeatherCache(timeSource: TimeSource): MemoryCache<Long, CurrentWeather> =
        MemoryCache(
            maxEntries = WEATHER_CACHE_SIZE,
            maxAge = CACHE_MAX_AGE,
            timeSource = timeSource,
        )
}
