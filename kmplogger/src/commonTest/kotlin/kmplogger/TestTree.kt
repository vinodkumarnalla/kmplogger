package kmplogger

/** A single call received by [TestTree.log]. */
data class LogEntry(val priority: Int, val tag: String?, val message: String, val t: Throwable?)

/** A tree that records every call to `log` so tests can assert on it. */
open class TestTree : KMPLogger.Tree() {
  val entries = mutableListOf<LogEntry>()

  override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
    entries += LogEntry(priority, tag, message, t)
  }

  /** Calls the protected `log` directly. Used until the public logging methods exist. */
  fun emit(priority: Int, tag: String?, message: String, t: Throwable?) {
    log(priority, tag, message, t)
  }
}
