package com.github.mwegrz.scalastructlog

import ch.qos.logback.classic.{ Level, Logger => Backend }
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import com.github.mwegrz.scalastructlog.slf4j.{ JsonObjectMarker, KeyValueMapMarker }
import com.github.mwegrz.scalastructlog.util.scalatest.UnitSpec
import org.json4s.{ JObject, JString }
import org.slf4j.LoggerFactory
import scala.jdk.CollectionConverters._

class LoggerBehaviorSpec extends UnitSpec {
  private def capture(level: Level)(log: => Unit): List[ILoggingEvent] = {
    val backend = LoggerFactory.getLogger(getClass).asInstanceOf[Backend]
    val previous = backend.getLevel
    val events = new ListAppender[ILoggingEvent]
    events.start()
    backend.addAppender(events)
    backend.setLevel(level)
    try {
      log
      events.list.asScala.toList
    } finally {
      backend.setLevel(previous)
      backend.detachAppender(events)
      events.stop()
    }
  }

  it("skips messages, tags and context at disabled levels but returns the cause") {
    def message: String = fail("evaluated message")
    def tags: Logger.Tags = fail("evaluated tags")
    def fields: KeyValueLogger.KeyValuePairs = fail("evaluated fields")
    def json: JObject = fail("evaluated JSON")
    val cause = new IllegalArgumentException
    val events = capture(Level.OFF) {
      Logger(getClass).info(message)
      KeyValueLogger(getClass).debug("disabled", fields)
      JsonLogger(getClass).warning("disabled", json)
      val returned: IllegalArgumentException = KeyValueLogger(getClass).error(tags, message, cause, fields)
      assert(returned eq cause)
    }
    assert(events.isEmpty)
  }

  it("forwards messages, levels, structured markers and exceptions") {
    val cause = new IllegalStateException("failed")
    val json = JObject("id" -> JString("abc"))
    val tags = (Logger.Tag("request"), Logger.Tag("test"))
    val events = capture(Level.DEBUG) {
      Logger(getClass).debug(tags, "started")
      val logger = KeyValueLogger[LoggerBehaviorSpec]()
      logger.info("received", "count" -> 1)
      logger.warning(tags, "retry", ("count" -> 2, "path" -> "/", "count" -> 3))
      val returned: IllegalStateException = JsonLogger(getClass).error(tags, "failed", cause, json)
      assert(returned eq cause)
    }
    assert(events.map(_.getLevel) == List(Level.DEBUG, Level.INFO, Level.WARN, Level.ERROR))
    assert(events.map(_.getMessage) == List("started", "received", "retry", "failed"))
    assert(events(1).getMarkerList.asScala.toList == List(KeyValueMapMarker(Map("count" -> 1))))
    assert(events(2).getMarkerList.asScala.toList == List(KeyValueMapMarker(Map("count" -> 2, "path" -> "/"))))
    assert(events(3).getMarkerList.asScala.toList == List(JsonObjectMarker(json)))
    assert(events(3).getThrowableProxy.getMessage == cause.getMessage)
  }
}
