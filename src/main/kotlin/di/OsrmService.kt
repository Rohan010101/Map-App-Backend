package com.example.di

import com.example.data.model.Route
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.*

class OsrmService(
    private val client: HttpClient
) {
    private val endpoint = "http://router.project-osrm.org"

    suspend fun route(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Route? {

        val url = "$endpoint/route/v1/driving/" +
                "$originLng,$originLat;$destLng,$destLat" +
                "?overview=full&geometries=geojson"

        return try {
            val response: HttpResponse = client.get(url)
            val json = Json.parseToJsonElement(response.bodyAsText()).jsonObject

            val routes = json["routes"]?.jsonArray ?: return null
            val firstRoute = routes.first().jsonObject

            val distance = firstRoute["distance"]!!.jsonPrimitive.double
            val duration = firstRoute["duration"]!!.jsonPrimitive.double
            val geometry = firstRoute["geometry"]!!
                .jsonObject["coordinates"]!!
                .jsonArray.map {
                    val arr = it.jsonArray
                    listOf(
                        arr[0].jsonPrimitive.double,
                        arr[1].jsonPrimitive.double
                    )
                }

            Route(
                geometry = geometry,
                distance = distance,
                duration = duration
            )

        } catch (e: Exception) {
            println("OSRM route request failed: ${e.message}")
            null
        }
    }
}