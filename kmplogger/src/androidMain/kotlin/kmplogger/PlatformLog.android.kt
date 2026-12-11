package kmplogger

import android.util.Log

internal actual fun platformLog(priority: Int, tag: String, message: String) {
  Log.println(priority, tag, message)
}
