package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class DebugTreeTest {
  private class Line(val priority: Int, val tag: String, val message: String)

  private val lines = mutableListOf<Line>()
  private var callers = listOf("kmplogger.KMPLogger\$Tree", "com.example.Foo", "com.example.Main")
  private val tree = KMPLogger.DebugTree({ callers }) { priority, tag, message ->
    lines += Line(priority, tag, message)
  }

  @Test
  fun writesPriorityTagAndMessage() {
    tree.warn("Net") { "slow" }

    val line = lines.single()
    assertEquals(Priority.WARN, line.priority)
    assertEquals("Net", line.tag)
    assertEquals("slow", line.message)
  }

  @Test
  fun missingTagUsesCallerClass() {
    tree.info { "hi" }
    assertEquals("Foo", lines.single().tag)
  }

  @Test
  fun explicitTagBeatsCallerClass() {
    tree.info("Net") { "hi" }
    assertEquals("Net", lines.single().tag)
  }

  @Test
  fun missingTagAndCallerUsesDefault() {
    callers = emptyList()
    tree.info { "hi" }
    assertEquals(KMPLogger.DebugTree.DEFAULT_TAG, lines.single().tag)
  }

  @Test
  fun throwableTraceIsAppended() {
    tree.error(throwable = IllegalStateException("boom")) { "failed" }

    val message = lines.single().message
    assertEquals(true, message.startsWith("failed\n"))
    assertEquals(true, "IllegalStateException: boom" in message)
  }

  @Test
  fun defaultConstructorCompiles() {
    // Writing to the real platform log is covered on-device, not in unit tests.
    KMPLogger.DebugTree()
  }

  @Test
  fun priorityLetters() {
    assertEquals("VDIWEA?", listOf(2, 3, 4, 5, 6, 7, 99).map { priorityLetter(it) }.joinToString(""))
  }
}
