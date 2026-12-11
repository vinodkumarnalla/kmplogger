package kmplogger

import platform.Foundation.NSLog

internal actual fun platformLog(priority: Int, tag: String, message: String) {
  NSLog("%@", "${priorityLetter(priority)}/$tag: $message")
}
