package com.example.ers

import zio.*
import zio.stream.*
import java.time.Instant

/**
 * Interface EventStore définissant les opérations de stockage et diffusion d'événements,
 * avec une implémentation en mémoire utilisant Ref (état) et Hub (pub/sub).
 */
trait EventStore {
  def create(input: CreateEvent): UIO[Event]
  def get(id: EventId): UIO[Option[Event]]
  def list(topic: Option[String]): UIO[List[Event]]
  def subscribe: ZStream[Any, Nothing, Event]
}

object EventStore {
  def create(input: CreateEvent): ZIO[EventStore, Nothing, Event] =
    ZIO.serviceWithZIO[EventStore](_.create(input))

  def get(id: EventId): ZIO[EventStore, Nothing, Option[Event]] =
    ZIO.serviceWithZIO[EventStore](_.get(id))

  def list(topic: Option[String]): ZIO[EventStore, Nothing, List[Event]] =
    ZIO.serviceWithZIO[EventStore](_.list(topic))

  def subscribe: ZStream[EventStore, Nothing, Event] =
    ZStream.serviceWithStream[EventStore](_.subscribe)
}

final case class InMemoryEventStore(
  seq: Ref[Long],
  events: Ref[Vector[Event]],
  hub: Hub[Event]
) extends EventStore {

  override def create(input: CreateEvent): UIO[Event] =
    for {
      nextId <- seq.updateAndGet(_ + 1)
      event   = Event(EventId(nextId), input.topic, input.payload, Instant.now())
      _      <- events.update(_ :+ event)
      _      <- hub.publish(event)
    } yield event

  override def get(id: EventId): UIO[Option[Event]] =
    events.get.map(_.find(_.id == id))

  override def list(topic: Option[String]): UIO[List[Event]] =
    events.get.map { vec =>
      topic match {
        case None        => vec.toList
        case Some(value) => vec.filter(_.topic == value).toList
      }
    }

  override def subscribe: ZStream[Any, Nothing, Event] =
    ZStream.fromHub(hub)
}

object InMemoryEventStore {
  val layer: ULayer[EventStore] =
    ZLayer.fromZIO {
      for {
        seq    <- Ref.make(0L)
        events <- Ref.make(Vector.empty[Event])
        hub    <- Hub.unbounded[Event]
      } yield InMemoryEventStore(seq, events, hub)
    }
}