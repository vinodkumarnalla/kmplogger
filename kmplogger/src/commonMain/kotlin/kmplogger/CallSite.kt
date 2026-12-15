package kmplogger

/**
 * Returns the class names of the current call stack, innermost first. May be empty when the
 * platform cannot provide them. Never throws.
 */
internal expect fun callerClassNames(): List<String>

/** Whether [className] belongs to this library, so it cannot be the caller. */
internal fun isLibraryClass(className: String): Boolean {
  val base = "kmplogger.KMPLogger"
  if (!className.startsWith(base)) return false
  return className.length == base.length || className[base.length] == '$' || className[base.length] == '.'
}

/** Returns the first class in [classNames] that is not part of this library, or `null`. */
internal fun firstCallerClass(classNames: List<String>): String? =
  classNames.firstOrNull { !isLibraryClass(it) }
