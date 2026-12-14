package kmplogger

import android.util.Log

internal actual fun platformLog(priority: Int, tag: String, message: String) {
  for (chunk in chunkMessage(message, MAX_LOG_LENGTH)) {
    Log.println(priority, tag, chunk)
  }
}

/** Android drops or truncates log entries longer than about 4000 characters. */
internal const val MAX_LOG_LENGTH: Int = 4000

/**
 * Splits [message] into pieces of at most [limit] characters. Lines are kept whole where they
 * fit. A single line longer than [limit] is cut at [limit]. An empty message gives one empty piece.
 */
internal fun chunkMessage(message: String, limit: Int): List<String> {
  require(limit > 0) { "limit must be positive" }
  if (message.length <= limit) return listOf(message)
  val chunks = mutableListOf<String>()
  for (line in message.split('\n')) {
    var start = 0
    do {
      val end = minOf(start + limit, line.length)
      chunks += line.substring(start, end)
      start = end
    } while (start < line.length)
  }
  return chunks
}
