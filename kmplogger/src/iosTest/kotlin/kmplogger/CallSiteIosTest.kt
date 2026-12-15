package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CallSiteIosTest {
  @Test
  fun readsClassFromSymbolicatedFrame() {
    assertEquals(
      "com.example.Foo",
      classNameFromFrame("3   app.kexe   0x1048a7c3c   kfun:com.example.Foo#bar(){}kotlin.Unit + 96"),
    )
    assertEquals(
      "com.example.Outer.Inner",
      classNameFromFrame("4   app.kexe   0x1048a7c3c   kfun:com.example.Outer.Inner#run(kotlin.Int){} + 12"),
    )
  }

  @Test
  fun dropsGeneratedSegments() {
    assertEquals(
      "com.example.Foo",
      classNameFromFrame("5   app.kexe   0x10   kfun:com.example.Foo.\$bar\$lambda\$0#invoke(){} + 4"),
    )
  }

  @Test
  fun lambdaFrameGivesEnclosingClass() {
    assertEquals(
      "kmplogger.CallSiteIosTest",
      classNameFromFrame("1   t.kexe   0x10   kfun:kmplogger.CallSiteIosTest.CallSiteIosTest\$run\$1.invoke#internal + 367"),
    )
  }

  @Test
  fun unreadableFramesGiveNoClass() {
    assertNull(classNameFromFrame("2   app.kexe   0x1048a7c3c   0x1048a7c3c + 96"))
    assertNull(classNameFromFrame("2   libsystem_c.dylib   0x18a   abort + 12"))
    assertNull(classNameFromFrame("2   app.kexe   0x10   kfun:#topLevel(){} + 4"))
    assertNull(classNameFromFrame("2   app.kexe   0x10   kfun:com.example#topLevel(){} + 4"))
    assertNull(classNameFromFrame(""))
  }

  @Test
  fun walkingTheStackDoesNotThrow() {
    // Symbols may be missing, so only check that it returns a list without the Throwable frame.
    assertEquals(false, "kotlin.Throwable" in callerClassNames())
  }

  @Test
  fun callerClassIsFoundWhenSymbolsExist() {
    val lines = mutableListOf<String>()
    KMPLogger.DebugTree { _, tag, _ -> lines += tag }.info { "hi" }
    // Debug test binaries carry symbols, so the calling class is found.
    assertEquals("CallSiteIosTest", lines.single())
  }

  @Test
  fun tagFallsBackToDefaultWithoutSymbols() {
    val lines = mutableListOf<String>()
    KMPLogger.DebugTree({ emptyList() }) { _, tag, _ -> lines += tag }.info { "hi" }
    assertEquals(listOf(KMPLogger.DebugTree.DEFAULT_TAG), lines)
  }
}
