package kmplogger

/** Logging for Kotlin Multiplatform. */
public class KMPLogger private constructor() {

  /** A facade for handling logging calls. Install instances via `KMPLogger.plant()`. */
  public abstract class Tree {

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
