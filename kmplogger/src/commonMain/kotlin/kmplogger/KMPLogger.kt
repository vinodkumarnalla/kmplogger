package kmplogger

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {
    private val explicitTag = ExplicitTag()

    // Level functions take an optional [throwable]. Its stack trace is appended to the message
    // after a newline, or logged alone when there is no message.

    /** Logs a [Priority.VERBOSE] message. [message] is only evaluated when it is logged. */
    @JvmOverloads
    public fun verbose(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.VERBOSE, tag, throwable, message)
    }

    /** Logs a [Priority.DEBUG] message. [message] is only evaluated when it is logged. */
    @JvmOverloads
    public fun debug(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.DEBUG, tag, throwable, message)
    }

    /** Logs a [Priority.INFO] message. [message] is only evaluated when it is logged. */
    @JvmOverloads
    public fun info(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.INFO, tag, throwable, message)
    }

    /** Logs a [Priority.WARN] message. [message] is only evaluated when it is logged. */
    @JvmOverloads
    public fun warn(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.WARN, tag, throwable, message)
    }

    /** Logs a [Priority.ERROR] message. [message] is only evaluated when it is logged. */
    @JvmOverloads
    public fun error(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      log(Priority.ERROR, tag, throwable, message)
    }

    /** Logs a [Priority.ASSERT] message, for conditions that should never happen. */
    @JvmOverloads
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
    @JvmOverloads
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
      explicit: String?,
      throwable: Throwable?,
      message: (() -> String)?,
    ) {
      // An inferred tag is resolved first so that isLoggable sees it.
      val tag = explicit ?: inferTag()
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

    /**
     * Hands an already formatted message to this tree, honouring its [isLoggable] filter. Used
     * by [KMPLogger.asTree] to forward to planted trees without formatting twice.
     */
    internal fun dispatch(priority: Int, explicit: String?, message: String, t: Throwable?) {
      val tag = explicit ?: inferTag()
      if (isLoggable(tag, priority)) log(priority, tag, message, t)
    }

    /** Tag to use when a call has none. Returns `null` by default, so the call stays untagged. */
    internal open fun inferTag(): String? = null
  }

  /**
   * A tree that writes to the platform's logging system: logcat on Android, the system log on
   * iOS. A call without a tag is tagged with the name of the class that made the call. When that
   * cannot be found, [DEFAULT_TAG] is used.
   */
  public open class DebugTree internal constructor(
    private val callerClasses: () -> List<String>,
    private val output: (priority: Int, tag: String, message: String) -> Unit,
  ) : Tree() {
    public constructor() : this(::callerClassNames, ::platformLog)

    // Real call-site discovery with a custom output, for tests.
    internal constructor(
      output: (priority: Int, tag: String, message: String) -> Unit,
    ) : this(::callerClassNames, output)

    override fun inferTag(): String? {
      val className = firstCallerClass(callerClasses()) ?: return null
      return createStackElementTag(className)
    }

    /**
     * Returns the tag for a call made from [className], the fully qualified name of the calling
     * class. Override to change it. The default is the simple class name, without anonymous
     * class and lambda suffixes. A `null` result leaves the call untagged.
     */
    protected open fun createStackElementTag(className: String): String? = defaultTag(className)

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
      output(priority, tag ?: DEFAULT_TAG, message)
    }

    public companion object {
      /** Tag used when a call has none. */
      public const val DEFAULT_TAG: String = "KMPLogger"
    }
  }

  /** Static entry point for logging. Trees are planted here. */
  @OptIn(ExperimentalAtomicApi::class)
  public companion object Loggers {
    // The list is never mutated. Each change swaps in a new list with compare-and-set, so
    // readers always see a consistent snapshot and writers never lose each other's updates.
    private val trees = AtomicReference<List<Tree>>(emptyList())

    // A tree that forwards each call to every planted tree. Created once so it can be rejected
    // by plant(), which prevents it from forwarding to itself forever.
    private val facade = object : Tree() {
      override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        trees.load().forEach { it.dispatch(priority, tag, message, t) }
      }
    }

    /**
     * Returns a [Tree] that forwards every call to all planted trees. Use it to inject logging
     * into code that takes a [Tree], or to swap it in tests. It cannot be planted.
     */
    @JvmStatic
    public fun asTree(): Tree = facade

    /**
     * Adds [tree] to the forest. Safe to call from any thread.
     *
     * @throws IllegalArgumentException if [tree] is the one returned by [asTree].
     */
    @JvmStatic
    public fun plant(tree: Tree) {
      require(tree !== facade) { "Cannot plant KMPLogger into itself." }
      update { it + tree }
    }

    /**
     * Adds every tree in [trees], in order, as one atomic change.
     *
     * @throws IllegalArgumentException if one is the tree returned by [asTree]. Nothing is added.
     */
    @JvmStatic
    public fun plant(vararg trees: Tree) {
      require(trees.none { it === facade }) { "Cannot plant KMPLogger into itself." }
      val added = trees.toList()
      update { it + added }
    }

    /**
     * Removes [tree] from the forest. Safe to call from any thread.
     *
     * @throws IllegalArgumentException if [tree] is not planted.
     */
    @JvmStatic
    public fun uproot(tree: Tree) {
      update { current ->
        val index = current.indexOf(tree)
        require(index >= 0) { "Cannot uproot tree which is not planted: $tree" }
        current.toMutableList().apply { removeAt(index) }.toList()
      }
    }

    /** Removes every planted tree. */
    @JvmStatic
    public fun uprootAll() {
      trees.store(emptyList())
    }

    /** Returns a read-only copy of the planted trees, in planting order. */
    @JvmStatic
    public fun forest(): List<Tree> = trees.load().toList()

    /** The number of planted trees. */
    public val treeCount: Int
      @JvmStatic get() = trees.load().size

    /**
     * Sets a one-time tag on every planted tree. Each tree applies it to its next call, then
     * clears it. Returns this object for chaining.
     */
    @JvmStatic
    public fun tag(tag: String): Loggers {
      trees.load().forEach { it.tag(tag) }
      return this
    }

    /** Logs at a [priority] chosen at runtime on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun log(
      priority: Int,
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.log(priority, tag, throwable, message) }
    }

    /** Logs at a [priority] chosen at runtime on every planted tree, formatting [format]. */
    @JvmStatic
    public fun log(
      priority: Int,
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.log(priority, tag, throwable, format, *args) }
    }

    /** Logs a [Priority.VERBOSE] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun verbose(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.verbose(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.VERBOSE] message on every planted tree. */
    @JvmStatic
    public fun verbose(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.verbose(tag, throwable, format, *args) }
    }

    /** Logs a [Priority.DEBUG] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun debug(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.debug(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.DEBUG] message on every planted tree. */
    @JvmStatic
    public fun debug(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.debug(tag, throwable, format, *args) }
    }

    /** Logs a [Priority.INFO] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun info(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.info(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.INFO] message on every planted tree. */
    @JvmStatic
    public fun info(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.info(tag, throwable, format, *args) }
    }

    /** Logs a [Priority.WARN] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun warn(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.warn(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.WARN] message on every planted tree. */
    @JvmStatic
    public fun warn(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.warn(tag, throwable, format, *args) }
    }

    /** Logs a [Priority.ERROR] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun error(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.error(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.ERROR] message on every planted tree. */
    @JvmStatic
    public fun error(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.error(tag, throwable, format, *args) }
    }

    /** Logs a [Priority.ASSERT] message on every planted tree. */
    @JvmOverloads
    @JvmStatic
    public fun assert(
      tag: String? = null,
      throwable: Throwable? = null,
      message: (() -> String)? = null,
    ) {
      trees.load().forEach { it.assert(tag, throwable, message) }
    }

    /** Logs a formatted [Priority.ASSERT] message on every planted tree. */
    @JvmStatic
    public fun assert(
      tag: String? = null,
      throwable: Throwable? = null,
      format: String,
      vararg args: Any?,
    ) {
      trees.load().forEach { it.assert(tag, throwable, format, *args) }
    }

    private inline fun update(change: (List<Tree>) -> List<Tree>) {
      while (true) {
        val current = trees.load()
        if (trees.compareAndSet(current, change(current))) return
      }
    }
  }
}
