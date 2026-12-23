package com.github.mwegrz.scalastructlog.logback

import java.time.Instant
import ch.qos.logback.classic.pattern.RootCauseFirstThrowableProxyConverter
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.LayoutBase
import com.github.mwegrz.scalastructlog.KeyValueLogger.{ Key, Value }
import com.github.mwegrz.scalastructlog.slf4j.KeyValueMapMarker
import scala.collection.immutable.ListMap
import scala.jdk.CollectionConverters._

class KeyValueLayout extends LayoutBase[ILoggingEvent] {
  import KeyValueLayout._

  override def doLayout(event: ILoggingEvent): String = {
    val time = Instant.ofEpochMilli(event.getTimeStamp).toString
    val message = event.getFormattedMessage
    val level = event.getLevel.levelStr.toLowerCase
    val logger = event.getLoggerName
    val stacktrace = throwableConverter.convert(event)
    val baseMap = ListMap("time" -> time, "level" -> level, "logger" -> logger, "message" -> message)
    val mdcMap = event.getMDCPropertyMap.asScala
    val markerMap = Option(event.getMarkerList)
      .flatMap(_.asScala.collectFirst { case m: KeyValueMapMarker => m.value })
      .getOrElse(ListMap.empty[Key, Value])
    (baseMap ++ mdcMap ++ markerMap).toList
      .map { case (key, value) =>
        s"${(if (key.contains(" ")) "\"" + key.replace("\"", "\\\"") + "\"" else key).replace("\n", "\\n")}=" +
          s"${(if (value.toString.contains(" ")) "\"" + value.toString.replace("\"", "\\\"") + "\""
               else value.toString).replace("\n", "\\n")}"
      }
      .mkString(" ") + "\n" + (if (stacktrace.nonEmpty) stacktrace else "")
  }
}

object KeyValueLayout {
  private val throwableConverter = new RootCauseFirstThrowableProxyConverter
  throwableConverter.start()
}
