package com.antoniocoronil.climadestino.domain.repository.location

import com.antoniocoronil.climadestino.domain.model.location.Location

interface LocationRepository {
    suspend fun search(query: String): Result<List<Location>>
    suspend fun getById(id: Long): Result<Location>
}
