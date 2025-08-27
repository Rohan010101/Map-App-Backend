package com.example.routing

import com.example.di.NominatimService
import com.example.di.Services
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.placeRoutes(services: Services) {
    route("/places") {
        get("/search") {
            val query = call.request.queryParameters["query"]?.trim()
            if (query.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "query parameter required"))
                return@get
            }
            val results = services.nominatim.search(query)
            call.respond(results)
        }
    }
}
