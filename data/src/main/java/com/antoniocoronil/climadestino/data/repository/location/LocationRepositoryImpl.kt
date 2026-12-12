package com.antoniocoronil.climadestino.data.repository.location

import com.antoniocoronil.climadestino.data.cache.MemoryCache
import com.antoniocoronil.climadestino.data.mapper.location.toDomain
import com.antoniocoronil.climadestino.data.remote.geocoding.GeocodingApi
import com.antoniocoronil.climadestino.data.repository.resultOf
import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import javax.inject.Inject

internal class LocationRepositoryImpl @Inject constructor(
    private val api: GeocodingApi,
    private val searchCache: MemoryCache<String, List<Location>>,
    private val locationCache: MemoryCache<Long, Location>,
) : LocationRepository {

    override suspend fun search(query: String): Result<List<Location>> {
        val key = query.trim().lowercase()
        searchCache.get(key)?.let { return Result.success(it) }

        return resultOf {
            val locations = api.search(key).locations.orEmpty().map { it.toDomain() }
            searchCache.put(key, locations)
            locations.forEach { locationCache.put(it.id, it) }
            locations
        }
    }

    override suspend fun getById(id: Long): Result<Location> {
        locationCache.get(id)?.let { return Result.success(it) }

        return resultOf {
            val location = api.getById(id).toDomain()
            locationCache.put(id, location)
            location
        }
    }
}
