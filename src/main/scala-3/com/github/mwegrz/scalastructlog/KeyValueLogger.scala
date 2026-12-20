package com.github.mwegrz.scalastructlog

import scala.reflect.ClassTag
import scala.language.implicitConversions
import Logger.Tags
import com.github.mwegrz.scalastructlog.slf4j.Slf4jKeyValueAdapter

object KeyValueLogger {
  def apply[T](a: KeyValueAdapter): KeyValueLogger = new KeyValueLogger(a)

  def apply[T](c: Class[T]): KeyValueLogger =
    new KeyValueLogger(new Slf4jKeyValueAdapter(c))

  def apply[T]()(implicit ct: ClassTag[T]): KeyValueLogger =
    new KeyValueLogger(new Slf4jKeyValueAdapter(ct.runtimeClass))

  type Key = String
  type Value = Any
  type KeyValuePair = (String, Any)

  trait KeyValuePairs {
    val elems: Product

    // As on Scala 2, the first value wins for duplicate keys.
    def toMap: Map[Key, Value] = elems.productIterator.map(_.asInstanceOf[KeyValuePair]).toList.reverse.toMap
  }

  private final class TupleKeyValuePairs(val elems: Tuple) extends KeyValuePairs

  implicit def keyValuePairToKeyValuePairs(pair: KeyValuePair): KeyValuePairs =
    new TupleKeyValuePairs(Tuple1(pair))

  implicit def tupleToKeyValuePairs[T <: NonEmptyTuple](pairs: T)(using
      Tuple.Union[T] <:< KeyValuePair
  ): KeyValuePairs =
    new TupleKeyValuePairs(pairs)
}

class KeyValueLogger private (override val underlying: KeyValueAdapter) extends Logger(underlying) {
  import KeyValueLogger.KeyValuePairs

  inline def info(inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isInfoEnabled) underlying.info(message, context.toMap)

  inline def info(inline tags: Tags, inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message, context.toMap)

  inline def info[A <: Throwable](inline message: String, cause: A, inline context: KeyValuePairs): A = {
    if (underlying.isInfoEnabled) underlying.info(message, cause, context.toMap)
    cause
  }

  inline def info[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: KeyValuePairs
  ): A = {
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message, cause, context.toMap)
    cause
  }

  inline def debug(inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isDebugEnabled) underlying.debug(message, context.toMap)

  inline def debug(inline tags: Tags, inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message, context.toMap)

  inline def debug[A <: Throwable](inline message: String, cause: A, inline context: KeyValuePairs): A = {
    if (underlying.isDebugEnabled) underlying.debug(message, cause, context.toMap)
    cause
  }

  inline def debug[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: KeyValuePairs
  ): A = {
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message, cause, context.toMap)
    cause
  }

  inline def warning(inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isWarningEnabled) underlying.warning(message, context.toMap)

  inline def warning(inline tags: Tags, inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message, context.toMap)

  inline def warning[A <: Throwable](inline message: String, cause: A, inline context: KeyValuePairs): A = {
    if (underlying.isWarningEnabled) underlying.warning(message, cause, context.toMap)
    cause
  }

  inline def warning[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: KeyValuePairs
  ): A = {
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message, cause, context.toMap)
    cause
  }

  inline def error(inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isErrorEnabled) underlying.error(message, context.toMap)

  inline def error(inline tags: Tags, inline message: String, inline context: KeyValuePairs): Unit =
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message, context.toMap)

  inline def error[A <: Throwable](inline message: String, cause: A, inline context: KeyValuePairs): A = {
    if (underlying.isErrorEnabled) underlying.error(message, cause, context.toMap)
    cause
  }

  inline def error[A <: Throwable](
      inline tags: Tags,
      inline message: String,
      cause: A,
      inline context: KeyValuePairs
  ): A = {
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message, cause, context.toMap)
    cause
  }
}
