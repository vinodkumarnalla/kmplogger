package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TreeTest {
  @Test
  fun eachLevelMapsToItsPriority() {
    val tree = TestTree()

    tree.verbose { "verbose" }
    tree.debug { "debug" }
    tree.info { "info" }
    tree.warn { "warn" }
    tree.error { "error" }
    tree.assert { "assert" }

    assertEquals(
      listOf(
        LogEntry(Priority.VERBOSE, null, "verbose", null),
        LogEntry(Priority.DEBUG, null, "debug", null),
        LogEntry(Priority.INFO, null, "info", null),
        LogEntry(Priority.WARN, null, "warn", null),
        LogEntry(Priority.ERROR, null, "error", null),
        LogEntry(Priority.ASSERT, null, "assert", null),
      ),
      tree.entries,
    )
  }

  @Test
  fun tagIsPassedToLog() {
    val tree = TestTree()

    tree.info("Net") { "connected" }

    assertEquals(listOf(LogEntry(Priority.INFO, "Net", "connected", null)), tree.entries)
  }

  @Test
  fun emptyMessageIsSwallowed() {
    val tree = TestTree()

    tree.debug { "" }

    assertEquals(emptyList(), tree.entries)
  }

  @Test
  fun templatesAreResolvedByTheCaller() {
    val tree = TestTree()
    val count = 3

    tree.info { "loaded $count items, 100%" }

    assertEquals(listOf(LogEntry(Priority.INFO, null, "loaded 3 items, 100%", null)), tree.entries)
  }

  @Test
  fun logReceivesArgumentsUnchanged() {
    val tree = TestTree()
    val error = IllegalStateException("boom")

    tree.emit(Priority.ERROR, "Tag", "message", error)
    tree.emit(Priority.DEBUG, null, "", null)

    assertEquals(
      listOf(
        LogEntry(Priority.ERROR, "Tag", "message", error),
        LogEntry(Priority.DEBUG, null, "", null),
      ),
      tree.entries,
    )
  }

  @Test
  fun messageWithThrowableAppendsStackTrace() {
    val tree = TestTree()
    val e = IllegalStateException("boom")

    tree.error("Net", e) { "failed" }

    assertEquals(
      listOf(LogEntry(Priority.ERROR, "Net", "failed\n" + e.stackTraceToString(), e)),
      tree.entries,
    )
  }

  @Test
  fun throwableOnlyLogsStackTrace() {
    val tree = TestTree()
    val e = IllegalStateException("boom")

    tree.error(throwable = e)

    assertEquals(listOf(LogEntry(Priority.ERROR, null, e.stackTraceToString(), e)), tree.entries)
  }

  @Test
  fun emptyMessageWithThrowableLogsStackTrace() {
    val tree = TestTree()
    val e = IllegalStateException("boom")

    tree.warn(throwable = e) { "" }

    assertEquals(listOf(LogEntry(Priority.WARN, null, e.stackTraceToString(), e)), tree.entries)
  }

  @Test
  fun noMessageAndNoThrowableIsSwallowed() {
    val tree = TestTree()

    tree.error()
    tree.error { "" }

    assertEquals(emptyList(), tree.entries)
  }

  @Test
  fun logAtSpecifiedPriority() {
    val tree = TestTree()
    val e = IllegalStateException("boom")

    tree.log(Priority.WARN, "Net") { "slow" }
    tree.log(Priority.ERROR, throwable = e)
    tree.log(Priority.INFO) { "" }

    assertEquals(
      listOf(
        LogEntry(Priority.WARN, "Net", "slow", null),
        LogEntry(Priority.ERROR, null, e.stackTraceToString(), e),
      ),
      tree.entries,
    )
  }

  @Test
  fun isLoggableFiltersByPriority() {
    val tree = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.WARN
    }

    tree.debug { "d" }
    tree.info { "i" }
    tree.warn { "w" }
    tree.error { "e" }

    assertEquals(listOf("w", "e"), tree.entries.map { it.message })
  }

  @Test
  fun isLoggableFiltersByTag() {
    val tree = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = tag != "Noisy"
    }

    tree.info("Noisy") { "a" }
    tree.info("Quiet") { "b" }
    tree.info { "c" }

    assertEquals(listOf("b", "c"), tree.entries.map { it.message })
  }

  @Test
  fun messageIsNotEvaluatedWhenFilteredOut() {
    val tree = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = false
    }
    var evaluated = false

    tree.error(throwable = IllegalStateException()) {
      evaluated = true
      "never"
    }

    assertFalse(evaluated)
    assertEquals(emptyList(), tree.entries)
  }

  @Test
  fun explicitTagAppliesToNextCallOnly() {
    val tree = TestTree()

    tree.tag("Once").info { "first" }
    tree.info { "second" }

    assertEquals(listOf("Once", null), tree.entries.map { it.tag })
  }

  @Test
  fun callTagWinsButExplicitTagIsStillCleared() {
    val tree = TestTree()

    tree.tag("Once").info("Call") { "first" }
    tree.info { "second" }

    assertEquals(listOf("Call", null), tree.entries.map { it.tag })
  }

  @Test
  fun explicitTagIsClearedWhenFilteredOut() {
    val tree = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.WARN
    }

    tree.tag("Once").debug { "filtered" }
    tree.warn { "kept" }

    assertEquals(listOf(null), tree.entries.map { it.tag })
  }

  @Test
  fun formatOverloadsMapToPriorities() {
    val tree = TestTree()

    tree.verbose(format = "v%d", args = arrayOf(1))
    tree.debug(format = "d%d", args = arrayOf(2))
    tree.info("T", null, "i%s", "x")
    tree.warn(format = "w%d", args = arrayOf(4))
    tree.error(format = "e%d", args = arrayOf(5))
    tree.assert(format = "a%d", args = arrayOf(6))

    assertEquals(
      listOf(
        LogEntry(Priority.VERBOSE, null, "v1", null),
        LogEntry(Priority.DEBUG, null, "d2", null),
        LogEntry(Priority.INFO, "T", "ix", null),
        LogEntry(Priority.WARN, null, "w4", null),
        LogEntry(Priority.ERROR, null, "e5", null),
        LogEntry(Priority.ASSERT, null, "a6", null),
      ),
      tree.entries,
    )
  }

  @Test
  fun formatWithThrowableAppendsStackTrace() {
    val tree = TestTree()
    val e = IllegalStateException("boom")

    tree.error("Net", e, "failed after %d tries", 3)

    assertEquals(
      listOf(LogEntry(Priority.ERROR, "Net", "failed after 3 tries\n" + e.stackTraceToString(), e)),
      tree.entries,
    )
  }

  @Test
  fun formatWithoutArgsIsLoggedAsIs() {
    val tree = TestTree()

    tree.info(format = "100% done %s")

    assertEquals(listOf("100% done %s"), tree.entries.map { it.message })
  }

  @Test
  fun logFormatAtSpecifiedPriority() {
    val tree = TestTree()

    tree.log(Priority.WARN, "Net", null, "%s is slow", "link")

    assertEquals(listOf(LogEntry(Priority.WARN, "Net", "link is slow", null)), tree.entries)
  }

  @Test
  fun formattingIsSkippedWhenFilteredOut() {
    val tree = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = false
    }
    var evaluated = false
    val arg = object {
      override fun toString(): String {
        evaluated = true
        return "x"
      }
    }

    tree.error(format = "%s", args = arrayOf(arg))

    assertFalse(evaluated)
    assertEquals(emptyList(), tree.entries)
  }

  @Test
  fun formatOverloadConsumesExplicitTag() {
    val tree = TestTree()

    tree.tag("Once").info(format = "a%d", args = arrayOf(1))
    tree.info(format = "b%d", args = arrayOf(2))

    assertEquals(listOf("Once", null), tree.entries.map { it.tag })
  }

  @Test
  fun badFormatDoesNotThrow() {
    val tree = TestTree()

    tree.info(format = "bad %q %d", args = arrayOf(1))
    tree.info(format = "%d", args = arrayOf("text"))

    assertEquals(listOf("bad %q %d [1]", "%d [text]"), tree.entries.map { it.message })
  }
}
