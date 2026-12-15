package kmplogger

import kotlinx.cinterop.ExperimentalForeignApi
import kmplogger.oslog.kmplogger_os_log
import platform.Foundation.NSBundle
import platform.darwin.OS_LOG_TYPE_DEBUG
import platform.darwin.OS_LOG_TYPE_DEFAULT
import platform.darwin.OS_LOG_TYPE_ERROR
import platform.darwin.OS_LOG_TYPE_FAULT
import platform.darwin.OS_LOG_TYPE_INFO

/** Settings for how [KMPLogger.DebugTree] writes to the Apple unified logging system. */
public object AppleLogging {
  /**
   * The `os_log` subsystem. When `null`, the app's bundle identifier is used, or `kmplogger`
   * if there is none. Read on every log call.
   */
  public var subsystem: String? = null
}

/** Maps a [Priority] to an `os_log_type_t`. Unknown values are treated as the default type. */
internal fun osLogType(priority: Int): UByte = when (priority) {
  Priority.VERBOSE, Priority.DEBUG -> OS_LOG_TYPE_DEBUG
  Priority.INFO -> OS_LOG_TYPE_INFO
  Priority.WARN -> OS_LOG_TYPE_DEFAULT
  Priority.ERROR -> OS_LOG_TYPE_ERROR
  Priority.ASSERT -> OS_LOG_TYPE_FAULT
  else -> OS_LOG_TYPE_DEFAULT
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun platformLog(priority: Int, tag: String, message: String) {
  val subsystem = AppleLogging.subsystem ?: NSBundle.mainBundle.bundleIdentifier ?: "kmplogger"
  kmplogger_os_log(subsystem, tag, osLogType(priority), message)
}
