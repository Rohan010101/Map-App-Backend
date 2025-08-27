package com.example.data.dto

import aws.smithy.kotlin.runtime.net.Host
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NominatimPlaceDto(
    @SerialName("place_id") val placeId: Long? = null,
    @SerialName("display_name") val displayName: String? = null,

    val name: String? = null,
    val address: Map<String, String>? = null,

    val lat: String,
    val lon: String
)


// Represents a single result from the Nominatim API.
// Nominatim is an API for geocoding (turning addresses into coordinates) and reverse geocoding (coordinates into addresses).
//
