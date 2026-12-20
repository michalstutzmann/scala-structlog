package com.github.mwegrz.scalastructlog

import com.github.mwegrz.scalastructlog.slf4j.Slf4jAdapter

import scala.reflect.ClassTag
import scala.language.implicitConversions

object Logger {
  def apply[T](c: Class[T]): Logger = new Logger(new Slf4jAdapter(c))

  def apply[T]()(implicit ct: ClassTag[T]): Logger = new Logger(new Slf4jAdapter(ct.runtimeClass))

  case class Tag(name: String)

  sealed trait Tags {
    val elems: Product

    def toList: List[Tag] = elems.productIterator.map(_.asInstanceOf[Tag]).toList
  }

  implicit def stringToTag(string: String): Tag = Tag(string)

  implicit def tagToTags(tag: Tag): Tags = Tuple1(tag)

  implicit class Tags1(override val elems: Tuple1[Tag]) extends Tags

  implicit class Tags2(override val elems: (Tag, Tag)) extends Tags

  implicit class Tags3(override val elems: (Tag, Tag, Tag)) extends Tags
}

class Logger(val underlying: Adapter) {
  import Logger.Tags

  inline def info(inline message: String): Unit =
    if (underlying.isInfoEnabled) underlying.info(message)

  inline def info[A <: Throwable](inline message: String, cause: A): A = {
    if (underlying.isInfoEnabled) underlying.info(message, cause)
    cause
  }

  inline def info(inline tags: Tags, inline message: String): Unit =
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message)

  inline def info[A <: Throwable](inline tags: Tags, inline message: String, cause: A): A = {
    if (underlying.isInfoEnabled) underlying.info(tags.toList, message, cause)
    cause
  }

  inline def debug(inline message: String): Unit =
    if (underlying.isDebugEnabled) underlying.debug(message)

  inline def debug[A <: Throwable](inline message: String, cause: A): A = {
    if (underlying.isDebugEnabled) underlying.debug(message, cause)
    cause
  }

  inline def debug(inline tags: Tags, inline message: String): Unit =
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message)

  inline def debug[A <: Throwable](inline tags: Tags, inline message: String, cause: A): A = {
    if (underlying.isDebugEnabled) underlying.debug(tags.toList, message, cause)
    cause
  }

  inline def warning(inline message: String): Unit =
    if (underlying.isWarningEnabled) underlying.warning(message)

  inline def warning[A <: Throwable](inline message: String, cause: A): A = {
    if (underlying.isWarningEnabled) underlying.warning(message, cause)
    cause
  }

  inline def warning(inline tags: Tags, inline message: String): Unit =
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message)

  inline def warning[A <: Throwable](inline tags: Tags, inline message: String, cause: A): A = {
    if (underlying.isWarningEnabled) underlying.warning(tags.toList, message, cause)
    cause
  }

  inline def error(inline message: String): Unit =
    if (underlying.isErrorEnabled) underlying.error(message)

  inline def error[A <: Throwable](inline message: String, cause: A): A = {
    if (underlying.isErrorEnabled) underlying.error(message, cause)
    cause
  }

  inline def error(inline tags: Tags, inline message: String): Unit =
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message)

  inline def error[A <: Throwable](inline tags: Tags, inline message: String, cause: A): A = {
    if (underlying.isErrorEnabled) underlying.error(tags.toList, message, cause)
    cause
  }
}
