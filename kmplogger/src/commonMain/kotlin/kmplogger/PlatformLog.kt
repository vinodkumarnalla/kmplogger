package kmplogger

/**
 * Writes one finished log line to the platform's logging system.
 *
 * @param priority One of the [Priority] constants.
 * @param tag Non-null tag for the line.
 * @param message Message to write, with any stack trace already appended.
 */
internal expect fun platformLog(priority: Int, tag: String, message: String)
