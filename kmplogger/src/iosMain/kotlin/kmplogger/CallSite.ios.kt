package kmplogger

import kotlin.experimental.ExperimentalNativeApi

// A frame looks like `3   app.kexe   0x1048a7c3c   kfun:com.example.Foo#bar(){} + 96`. The
// symbol is only readable when the binary has debug symbols. Without them no class is found.
private val SYMBOL = Regex("kfun:([^#\\s]+)#")

private val FUNCTION_INTERFACE = Regex("kotlin\\.Function\\d+")

/**
 * Extracts the class name from one Kotlin/Native stack frame, or `null` if the frame has no
 * readable Kotlin class symbol. Nested classes are written with dots, as in `com.example.Outer.Inner`.
 */
internal fun classNameFromFrame(frame: String): String? {
  val symbol = SYMBOL.find(frame)?.groupValues?.get(1) ?: return null
  // Cut at the first compiler-generated segment, such as `$bar$lambda$0` or `Foo$bar$1`. The
  // segments before it already name the enclosing class.
  val name = symbol.split('.').takeWhile { '$' !in it && it.isNotEmpty() }.joinToString(".")
  // A top-level function has only the package in its symbol, and packages are lowercase.
  return if (name.substringAfterLast('.').firstOrNull()?.isUpperCase() == true) name else null
}

@OptIn(ExperimentalNativeApi::class)
internal actual fun callerClassNames(): List<String> =
  try {
    Throwable().getStackTrace()
      .mapNotNull { classNameFromFrame(it) }
      // The Throwable constructor and function-reference adapters are never the caller.
      .filterNot { it == "kotlin.Throwable" || FUNCTION_INTERFACE.matches(it) }
  } catch (e: Throwable) {
    emptyList()
  }
