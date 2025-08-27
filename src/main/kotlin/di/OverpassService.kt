package com.example.di

import com.example.data.dto.OverpassResponse
import com.example.domain.models.POI
import com.example.domain.util.ExpiringCache
import com.example.domain.util.TokenBucket
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class OverpassService(
    private val client: HttpClient,
    private val cache: ExpiringCache<String, Any>,
    private val limiter: TokenBucket
) {
    private val endpoint = "https://overpass-api.de/api/interpreter"

    suspend fun poisAround(
        lat: Double,
        lon: Double,
        radiusMeters: Int = 1500,
        query: String? = null
    ): List<POI> {

        val q = (query ?: "").trim().lowercase()
        val cacheKey = "overpass:$lat:$lon:$radiusMeters:$q"
        (cache.get(cacheKey) as? List<*>)?.filterIsInstance<POI>()?.takeIf { it.isNotEmpty() }?.let {
            return it
        }

        if (!limiter.tryConsume()) {
            kotlinx.coroutines.delay(2000)
        }

        val baseTags = listOf("amenity", "shop", "tourism", "leisure")

        val tagged = when {
            q.contains("coffee") || q.contains("cafe") -> listOf("amenity=cafe")
            q.contains("restaurant") || q.contains("food") -> listOf("amenity=restaurant", "amenity=fast_food")
            q.contains("bank") || q.contains("atm") -> listOf("amenity=bank", "amenity=atm")
            q.contains("park") -> listOf("leisure=park")
            q.contains("pharma") -> listOf("amenity=pharmacy")
            q.contains("lib") -> listOf("amenity=library")
            q.contains("hospital") -> listOf("amenity=hospital")
            q.contains("super") || q.contains("grocery") -> listOf("shop=supermarket")
            else -> emptyList()
        }

        // build tag filter from a list like ["amenity=cafe"] or ["amenity","shop",...]
        fun buildTagFilter(tags: List<String>): String {
            return if (tags.isEmpty()) {
                baseTags.joinToString("") { "[$it]" }
            } else {
                tags.map {
                    val parts = it.split("=")
                    if (parts.size == 2) {
                        "[${parts[0]}=\"${parts[1]}\"]"
                    } else {
                        "[${parts[0]}]"
                    }
                }.joinToString("")
            }
        }

        suspend fun fetchPois(tags: List<String>): List<POI> {
            val tagFilters = if (tags.isEmpty()) baseTags else tags

            // Expand into separate query lines instead of combining filters
            val queryParts = tagFilters.joinToString("\n") { tag ->
                val parts = tag.split("=")
                val filter = if (parts.size == 2) {
                    "[${parts[0]}=\"${parts[1]}\"]"
                } else {
                    "[${parts[0]}]"
                }
                """
        node(around:$radiusMeters,$lat,$lon)$filter;
        way(around:$radiusMeters,$lat,$lon)$filter;
        relation(around:$radiusMeters,$lat,$lon)$filter;
        """.trimIndent()
            }

            val overpassQL = """
        [out:json][timeout:25];
        (
          $queryParts
        );
        out center tags;
    """.trimIndent()

            val resp: OverpassResponse? = try {
                client.post(endpoint) {
                    contentType(ContentType.Application.FormUrlEncoded)
                    setBody(listOf("data" to overpassQL).formUrlEncode())
                }.body()
            } catch (e: Exception) {
                println("Overpass request failed: ${e.message}")
                return emptyList()
            }

            println("Overpass returned elements: ${resp?.elements?.size}")

            return resp?.elements?.mapNotNull { el ->
                val (alat, alon) = when {
                    el.lat != null && el.lon != null -> el.lat to el.lon
                    el.center != null -> el.center.lat to el.center.lon
                    else -> null
                } ?: return@mapNotNull null

                val name = el.tags?.get("name")
                val cat = el.tags?.get("amenity")
                    ?: el.tags?.get("shop")
                    ?: el.tags?.get("tourism")
                    ?: el.tags?.get("leisure")

                val addr = listOfNotNull(
                    el.tags?.get("addr:housenumber"),
                    el.tags?.get("addr:street"),
                    el.tags?.get("addr:city")
                ).joinToString(" ").ifBlank { null }

                POI(
                    id = el.id.toString(),
                    name = name,
                    category = cat,
                    latitude = alat,
                    longitude = alon,
                    address = addr
                )
            } ?: emptyList()
        }

        // First try specific tags (if user provided a query)
        val pois = fetchPois(tagged)
        if (pois.isNotEmpty()) {
            cache.put(cacheKey, pois)
            return pois
        }

        // If empty, retry with broad fallback
        val fallbackPois = fetchPois(emptyList())
        cache.put(cacheKey, fallbackPois)
        return fallbackPois
    }
}
