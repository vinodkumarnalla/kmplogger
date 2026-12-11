package kmplogger

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class AsTreeTest {
  @AfterTest
  fun tearDown() {
    KMPLogger.uprootAll()
  }

  @Test
  fun asTreeForwardsToAllPlantedTrees() {
    val a = TestTree()
    val b = TestTree()
    KMPLogger.plant(a, b)

    KMPLogger.asTree().info("T") { "hello" }

    val expected = listOf(LogEntry(Priority.INFO, "T", "hello", null))
    assertEquals(expected, a.entries)
    assertEquals(expected, b.entries)
  }

  @Test
  fun asTreeReturnsSameInstance() {
    assertSame(KMPLogger.asTree(), KMPLogger.asTree())
  }

  @Test
  fun asTreeFormatsOnce() {
    val a = TestTree()
    KMPLogger.plant(a)

    KMPLogger.asTree().debug(null, null, "100%% of %s", "x")

    assertEquals("100% of x", a.entries.single().message)
  }

  @Test
  fun asTreeKeepsThrowableWithoutDuplicatingTrace() {
    val a = TestTree()
    KMPLogger.plant(a)
    val e = IllegalStateException("boom")

    KMPLogger.asTree().error(throwable = e) { "failed" }

    val entry = a.entries.single()
    assertSame(e, entry.t)
    assertEquals(1, Regex("IllegalStateException: boom").findAll(entry.message).count())
  }

  @Test
  fun asTreeHonoursPerTreeFilter() {
    val all = TestTree()
    val errors = object : TestTree() {
      override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.ERROR
    }
    KMPLogger.plant(all, errors)

    KMPLogger.asTree().info { "i" }

    assertEquals(1, all.entries.size)
    assertEquals(0, errors.entries.size)
  }

  @Test
  fun oneTimeTagOnAsTreeReachesPlantedTrees() {
    val a = TestTree()
    KMPLogger.plant(a)

    KMPLogger.asTree().tag("Once").info { "a" }
    KMPLogger.asTree().info { "b" }

    assertEquals(listOf("Once", null), a.entries.map { it.tag })
  }

  @Test
  fun callTagReplacesOneTimeTag() {
    val a = TestTree()
    KMPLogger.plant(a)

    KMPLogger.asTree().tag("Once").info("Call") { "a" }

    assertEquals("Call", a.entries.single().tag)
  }

  @Test
  fun plantingAsTreeIsRejected() {
    assertFailsWith<IllegalArgumentException> { KMPLogger.plant(KMPLogger.asTree()) }
    assertFailsWith<IllegalArgumentException> {
      KMPLogger.plant(TestTree(), KMPLogger.asTree())
    }
    assertEquals(0, KMPLogger.treeCount)
  }
}
