package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ChunkMessageTest {
  @Test
  fun shortMessageIsOneChunk() {
    assertEquals(listOf("hello\nworld"), chunkMessage("hello\nworld", 4000))
  }

  @Test
  fun emptyMessageIsOneEmptyChunk() {
    assertEquals(listOf(""), chunkMessage("", 4000))
  }

  @Test
  fun longMessageSplitsAtNewlines() {
    assertEquals(listOf("aaaa", "bbbb", "cc"), chunkMessage("aaaa\nbbbb\ncc", 5))
  }

  @Test
  fun lineLongerThanLimitIsCut() {
    assertEquals(listOf("abc", "def", "g", "hi"), chunkMessage("abcdefg\nhi", 3))
  }

  @Test
  fun chunkAcrossNewlinesAndLimit() {
    val long = "x".repeat(MAX_LOG_LENGTH + 10)
    val chunks = chunkMessage("first\n$long\nlast", MAX_LOG_LENGTH)

    assertEquals(listOf("first", "x".repeat(MAX_LOG_LENGTH), "x".repeat(10), "last"), chunks)
  }

  @Test
  fun limitMustBePositive() {
    assertFailsWith<IllegalArgumentException> { chunkMessage("a", 0) }
  }
}
