package com.example.data.repository

import com.example.data.model.Route
import com.example.di.OsrmService
import com.example.di.OverpassService
import com.example.domain.models.POI
import com.example.domain.repository.MapRepository

class MapRepositoryImpl(
    private val overpassService: OverpassService,
    private val osrmService: OsrmService
) : MapRepository {


    override suspend fun getPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI> {
        return overpassService.poisAround(lat, lon, radius, null)
    }

    override suspend fun searchPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI> {
        return overpassService.poisAround(lat, lon, radius, q)
    }

    override suspend fun getRoute(originLat: Double, originLng: Double, destLat: Double, destLng: Double): Route? {
        return osrmService.route(originLat, originLng, destLat, destLng)
    }

}