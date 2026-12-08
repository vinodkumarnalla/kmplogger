package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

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
}
