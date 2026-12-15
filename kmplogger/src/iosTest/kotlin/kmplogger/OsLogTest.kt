package kmplogger

import platform.darwin.OS_LOG_TYPE_DEBUG
import platform.darwin.OS_LOG_TYPE_DEFAULT
import platform.darwin.OS_LOG_TYPE_ERROR
import platform.darwin.OS_LOG_TYPE_FAULT
import platform.darwin.OS_LOG_TYPE_INFO
import kotlin.test.Test
import kotlin.test.assertEquals

class OsLogTest {
  @Test
  fun priorityMapsToOsLogType() {
    assertEquals(OS_LOG_TYPE_DEBUG, osLogType(Priority.VERBOSE))
    assertEquals(OS_LOG_TYPE_DEBUG, osLogType(Priority.DEBUG))
    assertEquals(OS_LOG_TYPE_INFO, osLogType(Priority.INFO))
    assertEquals(OS_LOG_TYPE_DEFAULT, osLogType(Priority.WARN))
    assertEquals(OS_LOG_TYPE_ERROR, osLogType(Priority.ERROR))
    assertEquals(OS_LOG_TYPE_FAULT, osLogType(Priority.ASSERT))
    assertEquals(OS_LOG_TYPE_DEFAULT, osLogType(99))
  }

  @Test
  fun writingDoesNotThrow() {
    AppleLogging.subsystem = "kmplogger.test"
    try {
      KMPLogger.DebugTree().error("OsLogTest") { "written through os_log" }
      KMPLogger.DebugTree().info { "default tag, ünïcode ✓ and %s %d" }
    } finally {
      AppleLogging.subsystem = null
    }
  }
}
