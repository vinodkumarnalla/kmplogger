package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class TreeTest {
  @Test
  fun eachLevelMapsToItsPriority() {
    val tree = TestTree()

    tree.v("verbose")
    tree.d("debug")
    tree.i("info")
    tree.w("warn")
    tree.e("error")
    tree.wtf("assert")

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
  fun nullOrEmptyMessageIsSwallowed() {
    val tree = TestTree()

    tree.d(null)
    tree.d("")

    assertEquals(emptyList(), tree.entries)
  }

  @Test
  fun argsDoNotFormatYet() {
    val tree = TestTree()

    tree.i("100%", 1, 2)

    assertEquals(listOf(LogEntry(Priority.INFO, null, "100%", null)), tree.entries)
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
