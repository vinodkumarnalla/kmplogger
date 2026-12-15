package sample

import kmplogger.KMPLogger
import kmplogger.Priority

/** A custom tree that keeps recent warnings and errors so the screen can show them. */
object InAppTree : KMPLogger.Tree() {
  private const val MAX_LINES = 50

  private val lines = ArrayDeque<String>()

  /** Called after each new line, on the thread that logged. */
  @Volatile
  var onChange: (() -> Unit)? = null

  override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.WARN

  override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
    val firstLine = message.lineSequence().first()
    synchronized(lines) {
      lines.addLast("${priorityName(priority)} ${tag ?: "-"}: $firstLine")
      if (lines.size > MAX_LINES) lines.removeFirst()
    }
    onChange?.invoke()
  }

  fun clear() {
    synchronized(lines) { lines.clear() }
    onChange?.invoke()
  }

  fun snapshot(): List<String> = synchronized(lines) { lines.toList() }

  private fun priorityName(priority: Int): String = when (priority) {
    Priority.WARN -> "WARN "
    Priority.ERROR -> "ERROR"
    Priority.ASSERT -> "ASSERT"
    else -> "?"
  }
}
