package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FormatterTest {
  private fun fmt(format: String, vararg args: Any?): String = formatMessage(format, args)

  @Test
  fun plainTextIsUnchanged() {
    assertEquals("hello", fmt("hello"))
  }

  @Test
  fun stringAndIntegerSpecifiers() {
    assertEquals("user=bob id=42", fmt("user=%s id=%d", "bob", 42))
  }

  @Test
  fun integerTypes() {
    assertEquals("1 2 3 4", fmt("%d %d %d %d", 1.toByte(), 2.toShort(), 3, 4L))
  }

  @Test
  fun percentAndNewline() {
    assertEquals("100%\nok", fmt("100%%%nok"))
  }

  @Test
  fun nullArguments() {
    assertEquals("null null", fmt("%s %d", null, null))
  }

  @Test
  fun widthAndJustification() {
    assertEquals("[   ab]", fmt("[%5s]", "ab"))
    assertEquals("[ab   ]", fmt("[%-5s]", "ab"))
    assertEquals("[toolong]", fmt("[%3s]", "toolong"))
  }

  @Test
  fun zeroPadding() {
    assertEquals("00042", fmt("%05d", 42))
    assertEquals("-0042", fmt("%05d", -42))
  }

  @Test
  fun extraArgumentsAreIgnored() {
    assertEquals("a", fmt("%s", "a", "b"))
  }

  @Test
  fun missingArgumentFails() {
    assertFailsWith<IllegalArgumentException> { fmt("%s %s", "a") }
  }

  @Test
  fun wrongTypeFails() {
    assertFailsWith<IllegalArgumentException> { fmt("%d", "text") }
    assertFailsWith<IllegalArgumentException> { fmt("%d", 1.5) }
  }

  @Test
  fun unknownConversionFails() {
    assertFailsWith<IllegalArgumentException> { fmt("%q", 1) }
  }

  @Test
  fun trailingPercentFails() {
    assertFailsWith<IllegalArgumentException> { fmt("50%") }
  }

  @Test
  fun decimalDefaultsToSixPlaces() {
    assertEquals("3.141593", fmt("%f", 3.141592653))
    assertEquals("1.500000", fmt("%f", 1.5f))
  }

  @Test
  fun decimalPrecisionRoundsHalfUp() {
    assertEquals("3.14", fmt("%.2f", 3.14159))
    assertEquals("0.13", fmt("%.2f", 0.125))
    assertEquals("1.00", fmt("%.2f", 0.999))
    assertEquals("3", fmt("%.0f", 2.5))
    assertEquals("-2.50", fmt("%.2f", -2.5))
    assertEquals("0.05", fmt("%.2f", 0.05))
  }

  @Test
  fun decimalSpecialValuesAndWidth() {
    assertEquals("NaN", fmt("%f", Double.NaN))
    assertEquals("Infinity", fmt("%f", Double.POSITIVE_INFINITY))
    assertEquals("-Infinity", fmt("%f", Double.NEGATIVE_INFINITY))
    assertEquals("  3.14", fmt("%6.2f", 3.14159))
    assertEquals("003.14", fmt("%06.2f", 3.14159))
    assertEquals("-03.14", fmt("%06.2f", -3.14159))
  }

  @Test
  fun hexSpecifiers() {
    assertEquals("ff FF", fmt("%x %X", 255, 255))
    assertEquals("ffffffff", fmt("%x", -1))
    assertEquals("ff", fmt("%x", (-1).toByte()))
    assertEquals("ffffffffffffffff", fmt("%x", -1L))
    assertEquals("00ff", fmt("%04x", 255))
  }

  @Test
  fun booleanSpecifier() {
    assertEquals("true false false true", fmt("%b %b %b %b", true, false, null, "x"))
  }

  @Test
  fun charSpecifier() {
    assertEquals("a A", fmt("%c %c", 'a', 65))
  }

  @Test
  fun stringPrecisionTruncates() {
    assertEquals("hel", fmt("%.3s", "hello"))
  }

  @Test
  fun missingPrecisionDigitsFail() {
    assertFailsWith<IllegalArgumentException> { fmt("%.f", 1.0) }
  }

  @Test
  fun wrongTypesFail() {
    assertFailsWith<IllegalArgumentException> { fmt("%f", 1) }
    assertFailsWith<IllegalArgumentException> { fmt("%x", 1.5) }
    assertFailsWith<IllegalArgumentException> { fmt("%c", "ab") }
  }

  @Test
  fun safeFormatFallsBackWithoutThrowing() {
    assertEquals("bad %q [1, null]", safeFormatMessage("bad %q", arrayOf(1, null)))
    assertEquals("%s %s [a]", safeFormatMessage("%s %s", arrayOf("a")))
    assertEquals("ok 1", safeFormatMessage("ok %d", arrayOf(1)))
  }

  @Test
  fun widthAndPrecisionUpToTheLimitWork() {
    assertEquals(MAX_WIDTH, fmt("%${MAX_WIDTH}s", "x").length)
    assertEquals(MAX_WIDTH + 2, fmt("%.${MAX_WIDTH}f", 1.5).length)
  }

  @Test
  fun hugeWidthOrPrecisionFails() {
    assertFailsWith<IllegalArgumentException> { fmt("%${MAX_WIDTH + 1}s", "x") }
    assertFailsWith<IllegalArgumentException> { fmt("%2000000000s", "x") }
    // Larger than Int.MAX_VALUE: must fail without wrapping around.
    assertFailsWith<IllegalArgumentException> { fmt("%99999999999d", 1) }
    assertFailsWith<IllegalArgumentException> { fmt("%.2000000000f", 1.5) }
  }

  @Test
  fun hugeWidthFallsBackInsteadOfAllocating() {
    assertEquals("%2000000000s [x]", safeFormatMessage("%2000000000s", arrayOf("x")))
  }

  @Test
  fun throwingToStringFallsBack() {
    val bad = object {
      override fun toString(): String = throw IllegalStateException("boom")
    }
    val text = safeFormatMessage("value %s", arrayOf(bad, 2))
    assertEquals(true, text.startsWith("value %s ["), text)
    assertEquals(true, "toString() threw IllegalStateException" in text, text)
    assertEquals(true, text.endsWith(", 2]"), text)
  }

  @Test
  fun treeLogsHugeWidthWithoutCrashing() {
    val tree = TestTree()
    tree.info(null, null, "%2000000000s", "x")
    assertEquals("%2000000000s [x]", tree.entries.single().message)
  }
}
