package com.antoniocoronil.climadestino.domain.usecase

import com.antoniocoronil.climadestino.domain.model.Location
import com.antoniocoronil.climadestino.domain.repository.LocationRepository
import javax.inject.Inject

class GetLocationDetailUseCase @Inject constructor(private val repository: LocationRepository) {
    suspend operator fun invoke(id: Long): Result<Location> = repository.getById(id)
}
