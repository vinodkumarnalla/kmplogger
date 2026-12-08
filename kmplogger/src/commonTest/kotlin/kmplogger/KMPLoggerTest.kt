package kmplogger

import kotlin.test.Test
import kotlin.test.assertNotNull

class KMPLoggerTest {
  @Test
  fun entryPointExists() {
    assertNotNull(KMPLogger)
  }
}
