package com.example.data.repository

import com.example.di.OverpassService
import com.example.domain.models.POI
import com.example.domain.repository.MapRepository

class MapRepositoryImpl(
    private val overpassService: OverpassService
) : MapRepository {


    override suspend fun getPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI> {
        return overpassService.poisAround(lat, lon, radius, null)
    }

    override suspend fun searchPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI> {
        return overpassService.poisAround(lat, lon, radius, q)
    }

}