package com.antoniocoronil.climadestino.domain.usecase.location

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import javax.inject.Inject

class SearchLocationsUseCase @Inject constructor(private val repository: LocationRepository) {
    suspend operator fun invoke(query: String): Result<List<Location>> {
        val cleanQuery = query.trim()
        return if (cleanQuery.length < MIN_QUERY_LENGTH) {
            Result.success(emptyList())
        } else {
            repository.search(cleanQuery)
        }
    }

    companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}