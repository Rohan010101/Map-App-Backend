package com.example.domain.repository

import com.example.data.model.Route
import com.example.domain.models.POI

interface MapRepository {
    suspend fun getPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI>
    suspend fun searchPOIs(lat: Double, lon: Double, radius: Int, q: String?): List<POI>
    suspend fun getRoute(originLat: Double, originLng: Double, destLat: Double, destLng: Double): Route?
}
