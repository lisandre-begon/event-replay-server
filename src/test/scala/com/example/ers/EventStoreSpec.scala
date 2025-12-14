package com.example.ers

import zio.*
import zio.test.*
import zio.test.Assertion.*

/**
 * Basic tests for the InMemoryEventStore. Ensures that events can be created,
 * retrieved by ID and listed with or without topic filtering.
 */
object EventStoreSpec extends ZIOSpecDefault {

  private val eventStoreLayer = InMemoryEventStore.layer

  def spec: Spec[TestEnvironment with Scope, Any] =
    suite("EventStore")(
      test("create and get event") {
        val create = CreateEvent("topicA", "payload1")
        for {
          ev      <- EventStore.create(create)
          loaded  <- EventStore.get(ev.id)
        } yield assertTrue(loaded.contains(ev))
      },
      test("list events with and without topic filter") {
        val eventA = CreateEvent("a", "foo")
        val eventB = CreateEvent("b", "bar")
        for {
          a   <- EventStore.create(eventA)
          b   <- EventStore.create(eventB)
          all <- EventStore.list(None)
          onlyA <- EventStore.list(Some("a"))
          onlyB <- EventStore.list(Some("b"))
        } yield assertTrue(
          all.size == 2 && all.contains(a) && all.contains(b) &&
          onlyA == List(a) &&
          onlyB == List(b)
        )
      }
    ).provide(eventStoreLayer)
}