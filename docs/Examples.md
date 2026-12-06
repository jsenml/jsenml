# Examples

The [`examples/`][examples] folder holds runnable Kotlin applications. They are not published and use the root
package `com.example`.

## Consumers

[`example-webmvc`][example-webmvc] (Spring MVC) and [`example-webflux`][example-webflux] (Spring WebFlux, suspending
handlers) expose the same API on port 8080:

- `POST /packs` - accepts a pack in SenML JSON or CBOR, each with its own handler, and stores its resolved records;
  a pack breaking SenML rules is rejected with `400 Bad Request` and a Problem Details body;
- `GET /packs` - returns all stored records in the representation requested by `Accept`, SenML JSON by default;
- `DELETE /packs` - clears the stored records;
- `/` - redirects to Swagger UI, which shows the SenML schemas.

```shell
./gradlew :examples:example-webmvc:bootRun
./gradlew :examples:example-webflux:bootRun
```

Both listen on port 8080, so run one at a time. `example-webflux` also shows the `CodecCustomizer` needed for SenML CBOR
in WebFlux, see [Spring Boot](./Spring-Boot.md).

## Messaging

[`example-rabbitmq`][example-rabbitmq] and [`example-kafka`][example-kafka] exchange SenML packs as messages, each with
its own `docker-compose.yaml` setting up the broker:

```shell
docker compose -f examples/example-rabbitmq/docker-compose.yaml up -d
./gradlew :examples:example-rabbitmq:bootRun

docker compose -f examples/example-kafka/docker-compose.yaml up -d
./gradlew :examples:example-kafka:bootRun
```

The brokers move raw bytes and the application converts them with the codecs of [`SenmlJson`](./Codecs-and-Backends.md)
and `SenmlCbor`, with no messaging integration of JSenML needed:

- a scheduler publishes a pack of a random measurement every 5 seconds, alternating SenML JSON and CBOR;
- the publisher encodes the pack to the format named by the content type of the message (the `contentType` header of a
  Kafka record), and sets the header;
- the listener takes the raw message, reads the pack in the format named by the header, SenML CBOR or else SenML JSON,
  and stores its resolved records;
- after storing a pack, the listener publishes an audit event, a plain JSON `{"packsCount":1,"recordsCount":2}`, which
  another listener sums up.

A message that is not SenML, as well as a pack breaking SenML rules (a violation on `resolve`), fails the listener. It
is tried 3 times, then ends up in the dead letter queue (`measurements.dlq`) or topic (`measurements.DLT`):

- `example-rabbitmq` uses the retry of the listener container, then rejects the message without requeue to the dead
  letter exchange of its queue;
- `example-kafka` uses a `DefaultErrorHandler` with a `DeadLetterPublishingRecoverer`.

The tests start the broker in Testcontainers, so they need Docker. They send a single pack in each format, a flow of
packs in both formats, the audit events summed up apart from the packs, garbage with different content types, and a pack
breaking SenML rules, the last two counting 3 attempts and checking the dead letter queue or topic. The scheduler is
disabled in them with `example.scheduler.enabled=false`.

## Producer

[`example-producer`][example-producer] sends packs of random measurements of a simulated device, built with the Java builders:

```shell
./gradlew :examples:example-producer:runJson
./gradlew :examples:example-producer:runCbor
./gradlew :examples:example-producer:run --args="cbor --count=20 --interval-ms=500 --url=http://localhost:8080/packs"
```

Arguments are the representation (`json` or `cbor`) followed by optional `--url` (default
`http://localhost:8080/packs`), `--count` (default 10) and `--interval-ms` (default 1000). The `runJson` and `runCbor`
tasks send a single pack each; change their arguments in the producer's `build.gradle.kts`.

## IntelliJ IDEA

Importing the project creates `Run [example-webmvc]`, `Run [example-webflux]`, `Run [example-rabbitmq]` and
`Run [example-kafka]` run configurations.

[examples]: https://github.com/jsenml/jsenml/tree/main/examples
[example-webmvc]: https://github.com/jsenml/jsenml/tree/main/examples/example-webmvc
[example-webflux]: https://github.com/jsenml/jsenml/tree/main/examples/example-webflux
[example-producer]: https://github.com/jsenml/jsenml/tree/main/examples/example-producer
[example-rabbitmq]: https://github.com/jsenml/jsenml/tree/main/examples/example-rabbitmq
[example-kafka]: https://github.com/jsenml/jsenml/tree/main/examples/example-kafka
