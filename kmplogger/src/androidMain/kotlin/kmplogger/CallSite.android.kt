package kmplogger

internal actual fun callerClassNames(): List<String> =
  // Skip this function's own frame.
  Throwable().stackTrace.drop(1).map { it.className }
