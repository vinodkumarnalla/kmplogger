package kmplogger

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LoggersTest {
  @AfterTest
  fun tearDown() {
    KMPLogger.uprootAll()
  }

  @Test
  fun treeCount() {
    assertEquals(0, KMPLogger.treeCount)
    KMPLogger.plant(TestTree())
    KMPLogger.plant(TestTree())
    assertEquals(2, KMPLogger.treeCount)
  }

  @Test
  fun forestReturnsAllPlanted() {
    val first = TestTree()
    val second = TestTree()
    KMPLogger.plant(first)
    KMPLogger.plant(second)

    val forest = KMPLogger.forest()
    assertEquals(2, forest.size)
    assertSame(first, forest[0])
    assertSame(second, forest[1])
  }

  @Test
  fun plantVarargAddsAllInOrder() {
    val a = TestTree()
    val b = TestTree()
    KMPLogger.plant(a, b)
    assertEquals(listOf<KMPLogger.Tree>(a, b), KMPLogger.forest())
  }

  @Test
  fun forestReturnsCopy() {
    KMPLogger.plant(TestTree())
    val snapshot = KMPLogger.forest()
    KMPLogger.plant(TestTree())
    assertEquals(1, snapshot.size)
    assertEquals(2, KMPLogger.forest().size)
  }

  @Test
  fun uprootThrowsIfMissing() {
    assertFailsWith<IllegalArgumentException> { KMPLogger.uproot(TestTree()) }
  }

  @Test
  fun uprootRemovesTree() {
    val first = TestTree()
    val second = TestTree()
    KMPLogger.plant(first)
    KMPLogger.plant(second)

    KMPLogger.uproot(first)

    assertEquals(listOf<KMPLogger.Tree>(second), KMPLogger.forest())
  }

  @Test
  fun uprootAllRemovesAll() {
    KMPLogger.plant(TestTree())
    KMPLogger.plant(TestTree())

    KMPLogger.uprootAll()

    assertEquals(0, KMPLogger.treeCount)
    assertTrue(KMPLogger.forest().isEmpty())
  }
}
