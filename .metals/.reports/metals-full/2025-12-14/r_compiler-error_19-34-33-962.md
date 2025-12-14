file://<WORKSPACE>/src/main/scala/com/example/ers/http.scala
### java.lang.StringIndexOutOfBoundsException: Range [939, 1506) out of bounds for length 1500

occurred in the presentation compiler.

presentation compiler configuration:


action parameters:
offset: 942
uri: file://<WORKSPACE>/src/main/scala/com/example/ers/http.scala
text:
```scala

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

/*@@
      Method.GET / "events" -> handler { (req: Request) =>
        // Use Request#queryParam to access a single optional query parameter.
        val topic = req.queryParam("topic")
        EventStore.list(topic).map { list =>
          Response.json(list.toJson)
        }
      },

      Method.GET / "events" / int("id") -> handler { (id: Int, _: Request) =>
        EventStore.get(EventId(id.toLong)).map {
          case Some(event) => Response.json(event.toJson)
          case None        => Response.status(Status.NotFound)
        }
      }
    )
}
```



#### Error stacktrace:

```
java.base/jdk.internal.util.Preconditions$1.apply(Preconditions.java:55)
	java.base/jdk.internal.util.Preconditions$1.apply(Preconditions.java:52)
	java.base/jdk.internal.util.Preconditions$4.apply(Preconditions.java:213)
	java.base/jdk.internal.util.Preconditions$4.apply(Preconditions.java:210)
	java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:98)
	java.base/jdk.internal.util.Preconditions.outOfBoundsCheckFromToIndex(Preconditions.java:112)
	java.base/jdk.internal.util.Preconditions.checkFromToIndex(Preconditions.java:349)
	java.base/java.lang.String.checkBoundsBeginEnd(String.java:4865)
	java.base/java.lang.String.substring(String.java:2834)
	dotty.tools.pc.completions.CompletionProvider.mkItem$1(CompletionProvider.scala:248)
	dotty.tools.pc.completions.CompletionProvider.completionItems(CompletionProvider.scala:347)
	dotty.tools.pc.completions.CompletionProvider.$anonfun$1(CompletionProvider.scala:149)
	scala.collection.immutable.List.map(List.scala:247)
	dotty.tools.pc.completions.CompletionProvider.completions(CompletionProvider.scala:141)
	dotty.tools.pc.ScalaPresentationCompiler.complete$$anonfun$1(ScalaPresentationCompiler.scala:150)
```
#### Short summary: 

java.lang.StringIndexOutOfBoundsException: Range [939, 1506) out of bounds for length 1500