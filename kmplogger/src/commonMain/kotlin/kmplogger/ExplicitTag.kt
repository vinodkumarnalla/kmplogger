package kmplogger

/**
 * Holds a tag that applies to the next log call of one tree, then clears.
 * Thread-local on Android. On iOS it is an atomic value shared by all threads.
 */
internal expect class ExplicitTag() {
  fun set(tag: String?)

  /** Returns the stored tag and clears it. */
  fun take(): String?
}
