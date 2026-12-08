package kmplogger

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {

    /** Log a verbose message. [args] are not applied yet; formatting arrives in a later release. */
    public open fun v(message: String?, vararg args: Any?) {
      prepareLog(Priority.VERBOSE, message, args)
    }

    /** Log a debug message. */
    public open fun d(message: String?, vararg args: Any?) {
      prepareLog(Priority.DEBUG, message, args)
    }

    /** Log an info message. */
    public open fun i(message: String?, vararg args: Any?) {
      prepareLog(Priority.INFO, message, args)
    }

    /** Log a warning message. */
    public open fun w(message: String?, vararg args: Any?) {
      prepareLog(Priority.WARN, message, args)
    }

    /** Log an error message. */
    public open fun e(message: String?, vararg args: Any?) {
      prepareLog(Priority.ERROR, message, args)
    }

    /** Log an assert message, for conditions that should never happen. */
    public open fun wtf(message: String?, vararg args: Any?) {
      prepareLog(Priority.ASSERT, message, args)
    }

    @Suppress("UNUSED_PARAMETER")
    private fun prepareLog(priority: Int, message: String?, args: Array<out Any?>) {
      if (message.isNullOrEmpty()) {
        // Nothing to log without a message or a throwable.
        return
      }
      log(priority, null, message, null)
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
