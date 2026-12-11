package kmplogger

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LoggersForwardingTest {
  private val first = TestTree()
  private val second = TestTree()

  init {
    KMPLogger.plant(first)
    KMPLogger.plant(second)
  }

  @AfterTest
  fun tearDown() {
    KMPLogger.uprootAll()
  }

  @Test
  fun levelFunctionsReachEveryTree() {
    KMPLogger.verbose { "v" }
    KMPLogger.debug { "d" }
    KMPLogger.info { "i" }
    KMPLogger.warn { "w" }
    KMPLogger.error { "e" }
    KMPLogger.assert { "a" }

    val expected = listOf(
      LogEntry(Priority.VERBOSE, null, "v", null),
      LogEntry(Priority.DEBUG, null, "d", null),
      LogEntry(Priority.INFO, null, "i", null),
      LogEntry(Priority.WARN, null, "w", null),
      LogEntry(Priority.ERROR, null, "e", null),
      LogEntry(Priority.ASSERT, null, "a", null),
    )
    assertEquals(expected, first.entries)
    assertEquals(expected, second.entries)
  }

  @Test
  fun formattedLevelFunctionsReachEveryTree() {
    KMPLogger.info("Tag", null, "x=%d", 5)

    assertEquals(listOf(LogEntry(Priority.INFO, "Tag", "x=5", null)), first.entries)
    assertEquals(listOf(LogEntry(Priority.INFO, "Tag", "x=5", null)), second.entries)
  }

  @Test
  fun logAtRuntimePriorityReachesEveryTree() {
    KMPLogger.log(Priority.WARN, "T") { "m" }
    KMPLogger.log(Priority.ERROR, "T", null, "n=%s", "z")

    val expected = listOf(
      LogEntry(Priority.WARN, "T", "m", null),
      LogEntry(Priority.ERROR, "T", "n=z", null),
    )
    assertEquals(expected, first.entries)
    assertEquals(expected, second.entries)
  }

  @Test
  fun throwableReachesEveryTree() {
    val e = IllegalStateException("boom")
    KMPLogger.error(throwable = e)

    assertEquals(e, first.entries.single().t)
    assertEquals(e, second.entries.single().t)
  }

  @Test
  fun tagAppliesOnceToEveryTree() {
    KMPLogger.tag("Once").debug { "a" }
    KMPLogger.debug { "b" }

    assertEquals(listOf("Once", null), first.entries.map { it.tag })
    assertEquals(listOf("Once", null), second.entries.map { it.tag })
  }

  @Test
  fun tagReturnsLoggers() {
    assertEquals(KMPLogger.Loggers, KMPLogger.tag("x"))
  }

  @Test
  fun filteringIsPerTree() {
    val filtered = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.ERROR
    }
    KMPLogger.plant(filtered)

    KMPLogger.info { "i" }
    KMPLogger.error { "e" }

    assertEquals(2, first.entries.size)
    assertEquals(listOf("e"), filtered.entries.map { it.message })
  }

  @Test
  fun noTreesIsANoOp() {
    KMPLogger.uprootAll()
    KMPLogger.info { "nobody listens" }
    assertNull(first.entries.firstOrNull())
  }

  @Test
  fun recursion() {
    // A tree that logs through the facade from inside its own log call.
    var reentered = false
    val recursive = object : TestTree() {
      override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        super.log(priority, tag, message, t)
        if (!reentered) {
          reentered = true
          KMPLogger.debug { "nested" }
        }
      }
    }
    KMPLogger.plant(recursive)

    KMPLogger.info { "outer" }

    assertEquals(listOf("outer", "nested"), first.entries.map { it.message })
    assertEquals(listOf("outer", "nested"), recursive.entries.map { it.message })
  }
}
