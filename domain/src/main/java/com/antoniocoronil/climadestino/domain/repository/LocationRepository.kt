package com.antoniocoronil.climadestino.domain.repository

import com.antoniocoronil.climadestino.domain.model.Location

interface LocationRepository {
    suspend fun search(query: String): Result<List<Location>>
    suspend fun getById(id: Long): Result<Location>
}
