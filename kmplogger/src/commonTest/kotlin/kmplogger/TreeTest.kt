package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class TreeTest {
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
