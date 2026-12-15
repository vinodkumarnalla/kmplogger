package kmplogger

import android.os.Build
import android.util.Log

internal actual fun platformLog(priority: Int, tag: String, message: String) {
  val safeTag = truncateTag(tag, Build.VERSION.SDK_INT)
  for (chunk in chunkMessage(message, MAX_LOG_LENGTH)) {
    Log.println(priority, safeTag, chunk)
  }
}

/** Android before API 26 rejects tags longer than 23 characters. */
internal const val MAX_TAG_LENGTH: Int = 23

/** First API level that accepts tags of any length. */
internal const val NO_TAG_LIMIT_API: Int = 26

/**
 * Returns [tag] cut to [MAX_TAG_LENGTH] characters when [sdkInt] is below [NO_TAG_LIMIT_API],
 * and unchanged otherwise.
 */
internal fun truncateTag(tag: String, sdkInt: Int): String =
  if (sdkInt < NO_TAG_LIMIT_API && tag.length > MAX_TAG_LENGTH) tag.substring(0, MAX_TAG_LENGTH) else tag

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
