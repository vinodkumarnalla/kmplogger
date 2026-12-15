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

  @Test
  fun anonymousSuffixIsStripped() {
    object {
      fun run() = tree.debug { "hi" }
    }.run()
    // The numeric suffix goes. The enclosing function name stays, as in `Outer$method`.
    assertEquals(listOf("DebugTreeTagTest\$anonymousSuffixIsStripped"), tags)
  }

  @Test
  fun lambdaCallerIsStripped() {
    val action = Runnable { tree.debug { "hi" } }
    action.run()
    assertEquals(listOf("DebugTreeTagTest"), tags)
  }

  @Test
  fun debugTreeCanAlterCreatedTag() {
    val altering = object : KMPLogger.DebugTree({ _, tag, _ -> tags += tag }) {
      override fun createStackElementTag(className: String): String = "Custom:" + className.substringAfterLast('.')
    }
    altering.debug { "hi" }
    assertEquals(listOf("Custom:DebugTreeTagTest"), tags)
  }

  @Test
  fun nullFromCreateStackElementTagUsesDefault() {
    val none = object : KMPLogger.DebugTree({ _, tag, _ -> tags += tag }) {
      override fun createStackElementTag(className: String): String? = null
    }
    none.debug { "hi" }
    assertEquals(listOf(KMPLogger.DebugTree.DEFAULT_TAG), tags)
  }
}
