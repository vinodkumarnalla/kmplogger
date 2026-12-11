package kmplogger

import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LoggersConcurrencyTest {
  @AfterTest
  fun tearDown() {
    KMPLogger.uprootAll()
  }

  @Test
  fun concurrentPlantLosesNoTrees() {
    val threads = 8
    val perThread = 500
    val start = CountDownLatch(1)
    val workers = List(threads) {
      thread {
        start.await()
        repeat(perThread) { KMPLogger.plant(TestTree()) }
      }
    }
    start.countDown()
    workers.forEach { it.join() }

    assertEquals(threads * perThread, KMPLogger.treeCount)
  }

  @Test
  fun concurrentPlantAndUprootEndsEmpty() {
    val threads = 8
    val start = CountDownLatch(1)
    val workers = List(threads) {
      thread {
        start.await()
        repeat(500) {
          val tree = TestTree()
          KMPLogger.plant(tree)
          // Readers must always get a consistent list while others write.
          KMPLogger.forest()
          KMPLogger.uproot(tree)
        }
      }
    }
    start.countDown()
    workers.forEach { it.join() }

    assertEquals(0, KMPLogger.treeCount)
  }
}
