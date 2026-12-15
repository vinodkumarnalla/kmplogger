package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class TagTruncationTest {
  private val longTag = "ThisTagIsLongerThanTwentyThreeCharacters"

  @Test
  fun debugTreeTagTruncation() {
    assertEquals(longTag.take(23), truncateTag(longTag, 25))
    assertEquals(longTag.take(23), truncateTag(longTag, 21))
  }

  @Test
  fun debugTreeTagNoTruncation() {
    assertEquals(longTag, truncateTag(longTag, 26))
    assertEquals(longTag, truncateTag(longTag, 34))
  }

  @Test
  fun shortTagIsNeverChanged() {
    assertEquals("Net", truncateTag("Net", 21))
    val exact = "A".repeat(23)
    assertEquals(exact, truncateTag(exact, 21))
  }
}
