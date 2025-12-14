package com.example.ers

import zio.*
import zio.http.*
import zio.http.ChannelEvent.*
import zio.json.*

/**
 * Route WebSocket GET /ws/events qui diffuse en temps réel tous les nouveaux événements créés.
 */
object WsApi {
  import JsonCodecs.given

  val routes: Routes[EventStore, Response] =
    Routes(
      Method.GET / "ws" / "events" -> handler {
        Handler.webSocket { channel =>
          EventStore.subscribe.foreach { event =>
            channel.send(Read(WebSocketFrame.text(event.toJson)))
          }
        }.toResponse
      }
    )
}
