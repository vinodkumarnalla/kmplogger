package kmplogger

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {

    /** Logs a [Priority.VERBOSE] message. [message] is only evaluated when it is logged. */
    public fun verbose(tag: String? = null, message: () -> String) {
      dispatch(Priority.VERBOSE, tag, message)
    }

    /** Logs a [Priority.DEBUG] message. [message] is only evaluated when it is logged. */
    public fun debug(tag: String? = null, message: () -> String) {
      dispatch(Priority.DEBUG, tag, message)
    }

    /** Logs a [Priority.INFO] message. [message] is only evaluated when it is logged. */
    public fun info(tag: String? = null, message: () -> String) {
      dispatch(Priority.INFO, tag, message)
    }

    /** Logs a [Priority.WARN] message. [message] is only evaluated when it is logged. */
    public fun warn(tag: String? = null, message: () -> String) {
      dispatch(Priority.WARN, tag, message)
    }

    /** Logs a [Priority.ERROR] message. [message] is only evaluated when it is logged. */
    public fun error(tag: String? = null, message: () -> String) {
      dispatch(Priority.ERROR, tag, message)
    }

    /** Logs a [Priority.ASSERT] message, for conditions that should never happen. */
    public fun assert(tag: String? = null, message: () -> String) {
      dispatch(Priority.ASSERT, tag, message)
    }

    private inline fun dispatch(priority: Int, tag: String?, message: () -> String) {
      val text = message()
      // Nothing to log without a message.
      if (text.isEmpty()) return
      log(priority, tag, text, null)
    }

    /**
     * Write a log message to its destination. Called for all level-specific methods by default.
     *
     * @param priority Log level. See [Priority] for constants.
     * @param tag Explicit or inferred tag. May be `null`.
     * @param message Formatted log message.
     * @param t Accompanying exception. May be `null`.
     */
    protected abstract fun log(priority: Int, tag: String?, message: String, t: Throwable?)
  }

  /** Static entry point for logging. Trees are planted here. */
  public companion object Forest
}
