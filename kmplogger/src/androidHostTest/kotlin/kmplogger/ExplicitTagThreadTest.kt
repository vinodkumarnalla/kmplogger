package kmplogger

import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals

class ExplicitTagThreadTest {
  @Test
  fun explicitTagIsIsolatedPerThread() {
    val tree = TestTree()

    tree.tag("Main")
    thread { tree.info { "other" } }.join()
    tree.info { "main" }

    assertEquals(
      mapOf("other" to null, "main" to "Main"),
      tree.entries.associate { it.message to it.tag },
    )
  }
}
