package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class PriorityTest {
  @Test
  fun valuesAreOrderedFromVerboseToAssert() {
    assertEquals(
      listOf(2, 3, 4, 5, 6, 7),
      listOf(
        Priority.VERBOSE,
        Priority.DEBUG,
        Priority.INFO,
        Priority.WARN,
        Priority.ERROR,
        Priority.ASSERT,
      ),
    )
  }
}
