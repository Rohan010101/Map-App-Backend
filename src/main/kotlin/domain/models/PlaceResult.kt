package com.example.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class PlaceResult(
    val name: String,
    val lat: Double,
    val lon: Double,
    val displayName: String? = null
)


/*
PLACE RESULT
1. Ext API Search response
2. Focused on returning results quickly
*/