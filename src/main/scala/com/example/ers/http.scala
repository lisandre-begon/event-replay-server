package com.example.ers

import zio.*
import zio.http.*
import zio.json.*

/**
 * Définit les routes HTTP de l'API : POST /events pour créer un événement, 
 * GET /events pour lister (avec filtre optionnel par topic), et GET /events/:id pour récupérer un événement spécifique.
 */

object HttpApi {
  import JsonCodecs.given

  private def badRequest(msg: String) =
    Response.text(msg).copy(status = Status.BadRequest)

  val routes: Routes[EventStore, Response] =
    Routes(
      Method.POST / "events" -> handler { (req: Request) =>
        for {
          body <- req.body.asString
                    .mapError(e => Response.internalServerError(e.getMessage))
          createEvent <- ZIO
            .fromEither(body.fromJson[CreateEvent])
            .mapError(err => Response.badRequest(err))
          event <- EventStore.create(createEvent)
        } yield Response.json(event.toJson).copy(status = Status.Created)
      },

/**
  * Méthode GET pour tous les events
  */
      Method.GET / "events" -> handler { (req: Request) =>
        // Use Request#queryParam to access a single optional query parameter.
        val topic = req.queryParam("topic")
        EventStore.list(topic).map { list =>
          Response.json(list.toJson)
        }
      },

/**
  * Méthode GET pour un event précis
  */
      Method.GET / "events" / int("id") -> handler { (id: Int, _: Request) =>
        EventStore.get(EventId(id.toLong)).map {
          case Some(event) => Response.json(event.toJson)
          case None        => Response.status(Status.NotFound)
        }
      }
    )
}