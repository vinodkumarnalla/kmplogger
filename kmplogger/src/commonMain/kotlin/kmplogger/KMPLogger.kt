package kmplogger

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {
    private val explicitTag = ExplicitTag()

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

    /** Logs a [Priority.VERBOSE] message built with [formatMessage] from [format] and [args]. */
    public fun verbose(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.VERBOSE, tag, throwable, format, *args)
    }

    /** Logs a [Priority.DEBUG] message built with [formatMessage] from [format] and [args]. */
    public fun debug(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.DEBUG, tag, throwable, format, *args)
    }

    /** Logs a [Priority.INFO] message built with [formatMessage] from [format] and [args]. */
    public fun info(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.INFO, tag, throwable, format, *args)
    }

    /** Logs a [Priority.WARN] message built with [formatMessage] from [format] and [args]. */
    public fun warn(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.WARN, tag, throwable, format, *args)
    }

    /** Logs a [Priority.ERROR] message built with [formatMessage] from [format] and [args]. */
    public fun error(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.ERROR, tag, throwable, format, *args)
    }

    /** Logs a [Priority.ASSERT] message built with [formatMessage] from [format] and [args]. */
    public fun assert(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      log(Priority.ASSERT, tag, throwable, format, *args)
    }

    /**
     * Sets a tag for the next log call on this tree, then clears it. A tag passed to that call
     * takes precedence, but the one-time tag is still cleared. Returns this tree for chaining.
     */
    public fun tag(tag: String): Tree {
      explicitTag.set(tag)
      return this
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
      // Always consume the one-time tag, even when the call passes its own.
      val oneTimeTag = explicitTag.take()
      logResolved(priority, tag ?: oneTimeTag, throwable, message)
    }

    /**
     * Logs at a [priority] chosen at runtime, formatting [format] with [args]. Formatting only
     * runs when the call is loggable. With no [args], [format] is logged as is, so a literal `%`
     * is safe.
     * A malformed format or mismatched arguments never throw. The call logs the format followed
     * by the arguments in brackets instead.
     */
    public fun log(
      priority: Int,
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      val oneTimeTag = explicitTag.take()
      logResolved(priority, tag ?: oneTimeTag, throwable) {
        if (args.isEmpty()) format else safeFormatMessage(format, args)
      }
    }

    private fun logResolved(
      priority: Int,
      tag: String?,
      throwable: Throwable?,
      message: (() -> String)?,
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
  public companion object Loggers {
    // Replaced on every change, never mutated, so readers always see a consistent snapshot.
    private var trees: List<Tree> = emptyList()

    /** Adds [tree] to the forest. */
    public fun plant(tree: Tree) {
      trees = trees + tree
    }

    /**
     * Removes [tree] from the forest.
     *
     * @throws IllegalArgumentException if [tree] is not planted.
     */
    public fun uproot(tree: Tree) {
      val index = trees.indexOf(tree)
      require(index >= 0) { "Cannot uproot tree which is not planted: $tree" }
      trees = trees.toMutableList().apply { removeAt(index) }.toList()
    }

    /** Removes every planted tree. */
    public fun uprootAll() {
      trees = emptyList()
    }

    /** Returns a read-only copy of the planted trees, in planting order. */
    public fun forest(): List<Tree> = trees.toList()

    /** The number of planted trees. */
    public val treeCount: Int
      get() = trees.size
  }
}
