package com.example.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class POI(
    val id: String,
    val name: String? = null,
    val category: String? = null,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val distanceMeters: Double? = null
)


/*
POI
1. Mapping, Filtering Purpose
2. For internal purpose
3.
*/