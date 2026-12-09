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
}
