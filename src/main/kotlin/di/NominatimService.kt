package com.example.di

import com.example.data.dto.NominatimPlaceDto
import com.example.data.dto.PlaceResult
import com.example.domain.util.ExpiringCache
import com.example.domain.util.TokenBucket
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.delay

class NominatimService(
    private val client: HttpClient,     // Ktor HTTP client used to make network requests
    private val cache: ExpiringCache<String, Any>,      // Stores recent search results to avoid redundant requests
    private val limiter: TokenBucket        // Controls request rate to prevent exceeding Nominatim’s limits (avoiding HTTP 429 “Too Many Requests”).

) {

    private val base = "https://nominatim.openstreetmap.org/search"

    /**
     * Free, public endpoint — be polite:
     * - Set User-Agent (done in client)
     * - Low request rate (token bucket)
     * - Cache responses
     */


    suspend fun search(query: String, limit: Int = 10): List<PlaceResult> {
        val key = "nominatim:$query:$limit"
        (cache.get(key) as? List<PlaceResult>)?.let { return it }


        if (!limiter.tryConsume()) {
            // quick local backoff to avoid 429s
            delay(1000)
        }

        // Sends a GET request to "base" url
        val dto: List<NominatimPlaceDto> = client.get(base) {
            accept(ContentType.Application.Json)
            parameter("q", query)
            parameter("format", "json")
            parameter("limit", limit)
            parameter("addressdetails", 0)
            parameter("addressdetails", 1)
        }.body()


        // Converts NominatimPlaceDto → PlaceResult (your app’s internal model).
        val out = dto.map {
            PlaceResult(
                name = it.name ?: it.displayName ?: query,
                lat = it.lat.toDoubleOrNull() ?: 0.0,
                lon = it.lon.toDoubleOrNull() ?: 0.0,
                displayName = it.displayName,
                address = it.address
            )
        }.filter { it.lat != 0.0 || it.lon != 0.0 }

        cache.put(key, out)
        return out


    }

}