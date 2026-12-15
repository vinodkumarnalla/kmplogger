package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class DebugTreeTagTest {
  private val tags = mutableListOf<String>()
  private val tree = KMPLogger.DebugTree { _, tag, _ -> tags += tag }

  @Test
  fun debugTreeTagGeneration() {
    tree.debug { "hi" }
    assertEquals(listOf("DebugTreeTagTest"), tags)
  }

  @Test
  fun tagIsInferredThroughLoggers() {
    KMPLogger.plant(tree)
    try {
      KMPLogger.info { "hi" }
    } finally {
      KMPLogger.uprootAll()
    }
    assertEquals(listOf("DebugTreeTagTest"), tags)
  }

  @Test
  fun tagIsInferredThroughAsTree() {
    KMPLogger.plant(tree)
    try {
      KMPLogger.asTree().info { "hi" }
    } finally {
      KMPLogger.uprootAll()
    }
    assertEquals(listOf("DebugTreeTagTest"), tags)
  }

  @Test
  fun generatedTagIsLoggable() {
    val seen = mutableListOf<String?>()
    val filtering = object : KMPLogger.DebugTree({ _, _, _ -> }) {
      override fun isLoggable(tag: String?, priority: Int): Boolean {
        seen += tag
        return true
      }
    }
    filtering.debug { "hi" }
    assertEquals(listOf<String?>("DebugTreeTagTest"), seen)
  }
}
