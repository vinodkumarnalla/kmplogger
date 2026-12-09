package kmplogger

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {
    // Level functions take an optional [throwable]. Its stack trace is appended to the message
    // after a newline, or logged alone when there is no message.

    /** Logs a [Priority.VERBOSE] message. [message] is only evaluated when it is logged. */
    public fun verbose(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.VERBOSE, tag, throwable, message)
    }

    /** Logs a [Priority.DEBUG] message. [message] is only evaluated when it is logged. */
    public fun debug(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.DEBUG, tag, throwable, message)
    }

    /** Logs a [Priority.INFO] message. [message] is only evaluated when it is logged. */
    public fun info(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.INFO, tag, throwable, message)
    }

    /** Logs a [Priority.WARN] message. [message] is only evaluated when it is logged. */
    public fun warn(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.WARN, tag, throwable, message)
    }

    /** Logs a [Priority.ERROR] message. [message] is only evaluated when it is logged. */
    public fun error(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.ERROR, tag, throwable, message)
    }

    /** Logs a [Priority.ASSERT] message, for conditions that should never happen. */
    public fun assert(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.ASSERT, tag, throwable, message)
    }

    /**
     * Returns whether a call with this [tag] and [priority] should be logged. Override to filter.
     * When this returns `false`, the message lambda is not evaluated. Accepts every call by default.
     */
    public open fun isLoggable(tag: String?, priority: Int): Boolean = true

    /**
     * Logs at a [priority] chosen at runtime. The level functions delegate to this.
     * See [Priority] for constants.
     */
    public fun log(
      priority: Int,
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      // Skip building the message when the tree filters this call out.
      if (!isLoggable(tag, priority)) return
      val text = message?.invoke().orEmpty()
      val body = when {
        throwable == null -> text
        text.isEmpty() -> throwable.stackTraceToString()
        else -> text + "\n" + throwable.stackTraceToString()
      }
      // Nothing to log without a message or a throwable.
      if (body.isEmpty()) return
      log(priority, tag, body, throwable)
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
