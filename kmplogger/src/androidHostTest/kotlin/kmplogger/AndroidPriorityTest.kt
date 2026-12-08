package kmplogger

import android.util.Log
import kotlin.test.Test
import kotlin.test.assertEquals

class AndroidPriorityTest {
  @Test
  fun valuesMatchAndroidLog() {
    assertEquals(Log.VERBOSE, Priority.VERBOSE)
    assertEquals(Log.DEBUG, Priority.DEBUG)
    assertEquals(Log.INFO, Priority.INFO)
    assertEquals(Log.WARN, Priority.WARN)
    assertEquals(Log.ERROR, Priority.ERROR)
    assertEquals(Log.ASSERT, Priority.ASSERT)
  }
}
