package com.example.routing

import com.example.di.Services
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.mapRoutes(services: Services) {

    route("/map") {

        // Get all POIs
        get("/pois") {
            val lat = call.request.queryParameters["lat"]?.toDoubleOrNull()
            val lon = call.request.queryParameters["lon"]?.toDoubleOrNull()
            val radius = call.request.queryParameters["radius"]?.toIntOrNull() ?: 1500
            val q = call.request.queryParameters["q"] // optional filter

            if (lat == null || lon == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "lat & lon are required"))
                return@get
            }
            if (radius !in 100..5000) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "radius must be 100..5000"))
                return@get
            }

            val pois = services.mapRepository.getPOIs(lat, lon, radius, q)
            call.respond(HttpStatusCode.OK, pois)


        }

        // Search POIs
        get("/pois/search") {
            val lat = call.request.queryParameters["lat"]?.toDoubleOrNull()
            val lon = call.request.queryParameters["lon"]?.toDoubleOrNull()
            val radius = call.request.queryParameters["radius"]?.toIntOrNull() ?: 1500
            val q = call.request.queryParameters["q"]


            if (lat == null || lon == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "lat & lon are required"))
                return@get
            }

            val pois = services.mapRepository.searchPOIs(lat, lon, radius, q)
            call.respond(HttpStatusCode.OK, pois)
        }
    }
}
