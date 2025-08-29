package com.example.routing

import com.example.domain.repository.MapRepository
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.routeController(mapRepository: MapRepository) {
    get("/route") {
        val originLat = call.request.queryParameters["originLat"]?.toDoubleOrNull()
        val originLng = call.request.queryParameters["originLng"]?.toDoubleOrNull()
        val destLat = call.request.queryParameters["destLat"]?.toDoubleOrNull()
        val destLng = call.request.queryParameters["destLng"]?.toDoubleOrNull()

        if (originLat == null || originLng == null || destLat == null || destLng == null) {
            call.respond(mapOf("error" to "Missing coordinates"))
            return@get
        }

        val route = mapRepository.getRoute(originLat, originLng, destLat, destLng)
        if (route == null) {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "No route found"))
        } else {
            call.respond(HttpStatusCode.OK, route)
        }
    }
}
