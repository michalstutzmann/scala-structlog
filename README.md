# scala-structlog

Structured logging for Scala 2.13 and Scala 3. Attach key-value or JSON context to log entries and render them with
Logback layouts. The library is built on SLF4J.

## Installation

```scala
libraryDependencies += "com.github.mwegrz" %% "scala-structlog" % "<version>"
```

sbt selects `scala-structlog_2.13` or `scala-structlog_3` based on your project's Scala version.
Backend dependencies are optional. Add only the ones you use.

For either Scala version, the SLF4J and Logback dependencies are the same.

```scala
libraryDependencies ++= Seq(
  "org.slf4j" % "slf4j-api" % "2.0.20",
  "ch.qos.logback" % "logback-classic" % "1.6.10"
)
```

For JSON logging, add the json4s dependency for your Scala version.

```scala
// Scala 2.13
libraryDependencies += "org.json4s" %% "json4s-native" % "3.6.7"

// Scala 3
libraryDependencies += "org.json4s" %% "json4s-native" % "4.0.7"
```

## Usage

### Plain logger

```scala
import com.github.mwegrz.scalastructlog.{ Logger, Logging }

class Service extends Logging {
  log.info("Started")
}

val logger = Logger[Service]()
logger.warning("Something looks off")
```

### Key-value logger

Pass context as a tuple of up to 22 `key -> value` pairs:

```scala
import com.github.mwegrz.scalastructlog.{ KeyValueLogger, KeyValueLogging }

class Service extends KeyValueLogging {
  log.info("Request handled", ("path" -> "/users", "status" -> 200))
}

val logger = KeyValueLogger[Service]()
logger.error("Request failed", new Exception("Boom"), ("path" -> "/users", "status" -> 500))
```

The methods that take a `cause` return that throwable, so you can write `throw log.error("...", e, ctx)`.

### JSON logger

`JsonLogger` / `JsonLogging` take a json4s `JObject` as context.

### Levels and tags

Every logger has `debug`, `info`, `warning` and `error`. Each one comes in overloads with and without a `cause`
and with and without leading `tags`.

## Logback layouts

- `com.github.mwegrz.scalastructlog.logback.KeyValueLayout` writes `time=... level=... logger=... message=... key=value`
  lines. The line includes MDC entries and key-value context.
- `com.github.mwegrz.scalastructlog.logback.JsonLayout` writes one JSON object per line.

Example (HOCON config via [logback-hocon](https://github.com/mwegrz/logback-hocon)):

```hocon
logback.appenders.console {
  class = "ch.qos.logback.core.ConsoleAppender"
  encoder {
    class = "ch.qos.logback.core.encoder.LayoutWrappingEncoder"
    layout.class = "com.github.mwegrz.scalastructlog.logback.KeyValueLayout"
  }
}
```

## Contributing

See the [contribution guide](CONTRIBUTING.md) for development and release instructions.

## License

Apache License, Version 2.0. See [LICENSE](LICENSE).
