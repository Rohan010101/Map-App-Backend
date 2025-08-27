package com.example.data.dto

import kotlinx.serialization.Serializable


@Serializable
data class OverpassResponse(
    val elements: List<Element> = emptyList()
) {
    @Serializable
    data class Element(
        val id: Long,
        val type: String? = null, // node/way/relation
        val lat: Double? = null,
        val lon: Double? = null,
        val center: Center? = null, // for way/relation
        val tags: Map<String, String>? = null
    )
    @Serializable
    data class Center(val lat: Double, val lon: Double)
}


// Represents the response from the Overpass API, which is used to query OpenStreetMap data.
// Overpass allows you to get all kinds of map elements: nodes, ways, relations.


