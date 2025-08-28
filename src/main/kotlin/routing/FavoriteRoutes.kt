package com.example.routing

import com.example.data.dto.FavoriteRequest
import com.example.di.Services
import com.example.domain.models.Favorite
import com.example.logger
import com.example.util.toFavorite
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.favoriteRoutes(services: Services) {
    route("/favorites") {

        get {
            val list = services.favoritesRepository.list()
            call.respond(HttpStatusCode.OK, list)
        }

        post {
            val body = call.receive<FavoriteRequest>()
            call.application.log.info("post fav => body: $body.")
            val favorite = body.toFavorite()
            call.application.log.info("post fav => fav: $favorite.")
            val saved = services.favoritesRepository.upsert(favorite)
            call.respond(HttpStatusCode.Created, saved)
        }

        delete("/{id}") {
            val id = call.parameters["id"]
            if (id.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "id required"))
                return@delete
            }
            val removed = services.favoritesRepository.delete(id)
            if (removed) call.respond(HttpStatusCode.NoContent)
            else call.respond(HttpStatusCode.NotFound, mapOf("error" to "not found"))
        }
    }
}
