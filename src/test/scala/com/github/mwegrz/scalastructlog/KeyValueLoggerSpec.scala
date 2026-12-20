package com.github.mwegrz.scalastructlog

import com.github.mwegrz.scalastructlog.util.scalatest.UnitSpec

class KeyValueLoggerSpec extends UnitSpec {
  it("accepts custom KeyValuePairs implementations and keeps the first value for duplicate keys") {
    val context = new KeyValueLogger.KeyValuePairs {
      val elems: Product = ("id" -> 1, "id" -> 2, "path" -> "/")
    }
    assert(context.toMap == Map("id" -> 1, "path" -> "/"))
    KeyValueLogger[KeyValueLoggerSpec]().info("Request", context)
  }

  describe("A log entry") {
    it("should be properly printed") {
      Given("a logger, a message and context")
      val logger = KeyValueLogger[KeyValueLoggerSpec]()
      val message = "Test"
      val context = ("a" -> "a", "b" -> "b")
      When("logging")
      logger.error(message, new Exception("Error!"), context)
      Then("a valid message should be printed")
    }
  }
}
