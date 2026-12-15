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

// Anonymous classes and lambdas: Foo$1$2, Foo$$Lambda$12, Foo$$ExternalSyntheticLambda0 and
// the classes Kotlin generates for lambdas passed as Java interfaces (Foo$bar$$inlined$sam$...).
private val ANONYMOUS_SUFFIX = Regex("(\\$\\d+)+$")
private val LAMBDA_SUFFIX = Regex("(\\$\\$(Lambda|ExternalSyntheticLambda|inlined)|\\\$sam\\$).*$")

/**
 * Turns a fully qualified class name into a tag: the simple name, with anonymous class and
 * lambda suffixes removed. `com.example.Foo$1$2` becomes `Foo`. A nested class keeps its outer
 * name, so `com.example.Outer$Inner` becomes `Outer$Inner`.
 */
internal fun defaultTag(className: String): String =
  className
    .replace(LAMBDA_SUFFIX, "")
    .replace(ANONYMOUS_SUFFIX, "")
    .substringAfterLast('.')
