package com.example.ers

import zio.*
import zio.http.*

/**
 * Point d'entrée de l'application qui démarre le serveur HTTP/WebSocket sur le port 8080
 * et injecte les dépendances (EventStore en mémoire).
 */
object Main extends ZIOAppDefault {

  val appRoutes: Routes[EventStore, Response] =
    (HttpApi.routes ++ WsApi.routes)
      .handleError(e => e)

  override def run =
    Server
      .serve(appRoutes)
      .provide(
        Server.defaultWithPort(8080),
        InMemoryEventStore.layer
      )

}