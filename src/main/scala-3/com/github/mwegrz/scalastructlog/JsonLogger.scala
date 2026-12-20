package com.github.mwegrz.scalastructlog

import scala.reflect.ClassTag
import Logger.Tags
import com.github.mwegrz.scalastructlog.slf4j.Slf4jJsonAdapter

object JsonLogger {
  type JsonObject = org.json4s.JObject

  def apply[T](c: Class[T]): JsonLogger = new JsonLogger(new Slf4jJsonAdapter(c))

  def apply[T]()(implicit ct: ClassTag[T]): JsonLogger = new JsonLogger(new Slf4jJsonAdapter(ct.runtimeClass))
}

class JsonLogger private (override val underlying: JsonAdapter) extends Logger(underlying) {
  import JsonLogger.JsonObject

  inline def info(inline message: String, inline context: JsonObject): Unit =
    if (underlying.isInfoEnabled) underlying.info(message, context)

  inline def info(inline tags: Tags, inline message: String, inline context: JsonObject): Unit =
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message, context)

  inline def info[A <: Throwable](inline message: String, cause: A, inline context: JsonObject): A = {
    if (underlying.isInfoEnabled) underlying.info(message, cause, context)
    cause
  }

  inline def info[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: JsonObject
  ): A = {
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message, cause, context)
    cause
  }

  inline def debug(inline message: String, inline context: JsonObject): Unit =
    if (underlying.isDebugEnabled) underlying.debug(message, context)

  inline def debug(inline tags: Tags, inline message: String, inline context: JsonObject): Unit =
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message, context)

  inline def debug[A <: Throwable](inline message: String, cause: A, inline context: JsonObject): A = {
    if (underlying.isDebugEnabled) underlying.debug(message, cause, context)
    cause
  }

  inline def debug[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: JsonObject
  ): A = {
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message, cause, context)
    cause
  }

  inline def warning(inline message: String, inline context: JsonObject): Unit =
    if (underlying.isWarningEnabled) underlying.warning(message, context)

  inline def warning(inline tags: Tags, inline message: String, inline context: JsonObject): Unit =
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message, context)

  inline def warning[A <: Throwable](inline message: String, cause: A, inline context: JsonObject): A = {
    if (underlying.isWarningEnabled) underlying.warning(message, cause, context)
    cause
  }

  inline def warning[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: JsonObject
  ): A = {
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message, cause, context)
    cause
  }

  inline def error(inline message: String, inline context: JsonObject): Unit =
    if (underlying.isErrorEnabled) underlying.error(message, context)

  inline def error(inline tags: Tags, inline message: String, inline context: JsonObject): Unit =
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message, context)

  inline def error[A <: Throwable](inline message: String, cause: A, inline context: JsonObject): A = {
    if (underlying.isErrorEnabled) underlying.error(message, cause, context)
    cause
  }

  inline def error[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: JsonObject
  ): A = {
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message, cause, context)
    cause
  }
}
