package com.example.ers

import zio.json.*
import java.time.Instant

/**
 * Définit les modèles de données de l'application : Event (événement complet avec ID et timestamp),
 * CreateEvent (pour la création d'événements), et les codecs JSON pour les sérialiser/désérialiser.
 */

final case class EventId(value: Long) extends AnyVal

final case class Event(
  id: EventId,
  topic: String,
  payload: String,
  timestamp: Instant
)

final case class CreateEvent(
  topic: String,
  payload: String
)

object JsonCodecs {
  given JsonCodec[EventId]     = JsonCodec.long.transform(EventId(_), _.value)
  given JsonCodec[Instant]     = JsonCodec.string.transform(Instant.parse, _.toString)
  given JsonCodec[Event]       = DeriveJsonCodec.gen[Event]
  given JsonCodec[CreateEvent] = DeriveJsonCodec.gen[CreateEvent]
}