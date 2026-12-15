package sample

import kmplogger.AppleLogging
import kmplogger.KMPLogger
import kmplogger.Priority
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.update

/** A custom tree that keeps recent warnings and errors so the screen can show them. */
@OptIn(ExperimentalAtomicApi::class)
class InAppTree : KMPLogger.Tree() {
  private val lines = AtomicReference<List<String>>(emptyList())

  override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.WARN

  override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
    val name = when (priority) {
      Priority.WARN -> "WARN"
      Priority.ERROR -> "ERROR"
      else -> "ASSERT"
    }
    val line = "$name ${tag ?: "-"}: ${message.lineSequence().first()}"
    lines.update { (it + line).takeLast(MAX_LINES) }
  }

  fun snapshot(): List<String> = lines.load()

  fun clear() {
    lines.store(emptyList())
  }

  private companion object {
    const val MAX_LINES = 50
  }
}

/** Everything the iOS sample app logs. Swift calls these functions from its buttons. */
class SampleLogging {
  val screenTree = InAppTree()
  private var taps = 0

  /** Plants the trees. Call once at startup. */
  fun start() {
    // Written to the unified logging system under this subsystem.
    AppleLogging.subsystem = "io.github.vinodkumarnalla.kmplogger.sample"
    KMPLogger.plant(KMPLogger.DebugTree(), screenTree)
    KMPLogger.info("SampleApp") { "Planted ${KMPLogger.treeCount} trees" }
  }

  fun logEveryLevel() {
    taps++
    KMPLogger.verbose { "verbose, tap $taps" }
    KMPLogger.debug { "debug, tap $taps" }
    KMPLogger.info { "info, tap $taps" }
    KMPLogger.warn { "warn, tap $taps" }
    KMPLogger.error { "error, tap $taps" }
    KMPLogger.assert { "assert, tap $taps" }
  }

  fun logFormatted() {
    KMPLogger.info(null, null, "Loaded %d items in %.2f s (%s)", 42, 1.2345, "cache")
    // A bad format never throws. It logs the format and the arguments.
    KMPLogger.warn(null, null, "Broken %d format", "not a number")
  }

  fun logException() {
    try {
      "not a number".toInt()
    } catch (e: NumberFormatException) {
      KMPLogger.error(throwable = e) { "Could not parse input" }
    }
  }

  fun logTags() {
    KMPLogger.info("Checkout") { "explicit tag" }
    // Applies to the next call only.
    KMPLogger.tag("OneTime").warn { "one-time tag" }
    // No tag: on iOS it is the calling class when debug symbols exist, otherwise "KMPLogger".
    KMPLogger.warn { "no tag" }
  }

  fun logLongMessage() {
    val text = (1..400).joinToString("\n") { "line $it of a long message" }
    KMPLogger.info("Long") { text }
    KMPLogger.warn("Long") { "wrote ${text.length} characters" }
  }

  /** Swift calls this from a background queue, to log from another thread. */
  fun logFromBackgroundThread() {
    KMPLogger.info("Worker") { "running off the main thread" }
    KMPLogger.warn("Worker") { "done" }
  }

  /** Logs through the tree returned by `asTree()`, as injected code would. */
  fun logThroughAsTree() {
    KMPLogger.asTree().warn("AsTree") { "forwarded to every planted tree" }
  }

  fun screenLines(): String =
    screenTree.snapshot().joinToString("\n").ifEmpty { "Warnings and errors appear here." }

  fun clearScreen() {
    screenTree.clear()
  }
}
