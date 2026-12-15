package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CallSiteTest {
  @Test
  fun libraryClassesAreRecognised() {
    assertTrue(isLibraryClass("kmplogger.KMPLogger"))
    assertTrue(isLibraryClass("kmplogger.KMPLogger\$Tree"))
    assertTrue(isLibraryClass("kmplogger.KMPLogger\$DebugTree"))
    assertTrue(isLibraryClass("kmplogger.KMPLogger\$Loggers\$facade\$1"))
    assertTrue(isLibraryClass("kmplogger.KMPLogger.Tree"))
    assertFalse(isLibraryClass("kmplogger.KMPLoggerTest"))
    assertFalse(isLibraryClass("com.example.Foo"))
  }

  @Test
  fun firstFrameOutsideTheLibraryIsTheCaller() {
    val frames = listOf(
      "kmplogger.KMPLogger\$DebugTree",
      "kmplogger.KMPLogger\$Tree",
      "com.example.Foo",
      "com.example.Main",
    )
    assertEquals("com.example.Foo", firstCallerClass(frames))
  }

  @Test
  fun noCallerWhenEveryFrameIsInternal() {
    assertNull(firstCallerClass(listOf("kmplogger.KMPLogger\$Tree")))
    assertNull(firstCallerClass(emptyList()))
  }
}
