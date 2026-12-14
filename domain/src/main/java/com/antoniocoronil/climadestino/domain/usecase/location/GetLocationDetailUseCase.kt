package com.antoniocoronil.climadestino.domain.usecase.location

import com.antoniocoronil.climadestino.domain.model.location.Location
import com.antoniocoronil.climadestino.domain.repository.location.LocationRepository
import javax.inject.Inject

class GetLocationDetailUseCase @Inject constructor(private val repository: LocationRepository) {
    suspend operator fun invoke(id: Long): Result<Location> = repository.getById(id)
}
