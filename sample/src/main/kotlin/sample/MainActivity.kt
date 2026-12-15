package sample

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kmplogger.KMPLogger
import kotlin.concurrent.thread

class MainActivity : Activity() {
  private lateinit var output: TextView
  private var taps = 0

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // No tag: the tag is "MainActivity", taken from the calling class.
    KMPLogger.debug { "onCreate" }

    val column = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(32, 32, 32, 32)
    }
    output = TextView(this).apply { text = "Warnings and errors appear here." }

    column.addView(TextView(this).apply {
      text = "KMPLogger Sample"
      textSize = 22f
      setPadding(0, 0, 0, 24)
    })

    column.addButton("Log every level") { logEveryLevel() }
    column.addButton("Formatted message") { logFormatted() }
    column.addButton("Log an exception") { logException() }
    column.addButton("Explicit and one-time tags") { logTags() }
    column.addButton("Long message (chunked)") { logLongMessage() }
    column.addButton("Log from a background thread") { logFromThread() }
    column.addButton("Clear screen") { InAppTree.clear() }
    column.addView(output)

    // Apps targeting API 35+ draw under the system bars. Pad the content so nothing is hidden.
    setContentView(ScrollView(this).apply {
      fitsSystemWindows = true
      addView(column)
    })
  }

  override fun onResume() {
    super.onResume()
    InAppTree.onChange = { runOnUiThread { showLines() } }
    showLines()
  }

  override fun onPause() {
    InAppTree.onChange = null
    super.onPause()
  }

  private fun logEveryLevel() {
    taps++
    KMPLogger.verbose { "verbose, tap $taps" }
    KMPLogger.debug { "debug, tap $taps" }
    KMPLogger.info { "info, tap $taps" }
    KMPLogger.warn { "warn, tap $taps" }
    KMPLogger.error { "error, tap $taps" }
    KMPLogger.assert { "assert, tap $taps" }
  }

  private fun logFormatted() {
    KMPLogger.info(null, null, "Loaded %d items in %.2f s (%s)", 42, 1.2345, "cache")
    // A bad format never throws. It logs the format and the arguments.
    KMPLogger.warn(null, null, "Broken %d format", "not a number")
  }

  private fun logException() {
    try {
      Integer.parseInt("not a number")
    } catch (e: NumberFormatException) {
      KMPLogger.error(throwable = e) { "Could not parse input" }
    }
  }

  private fun logTags() {
    KMPLogger.info("Checkout") { "explicit tag" }
    // Applies to the next call only.
    KMPLogger.tag("OneTime").warn { "one-time tag" }
    KMPLogger.warn { "back to the inferred tag" }
  }

  private fun logLongMessage() {
    // Longer than 4000 characters, so logcat output is split into several lines.
    val text = (1..400).joinToString("\n") { "line $it of a long message" }
    KMPLogger.info("Long") { text }
    KMPLogger.warn("Long") { "wrote ${text.length} characters" }
  }

  private fun logFromThread() {
    thread(name = "worker") {
      KMPLogger.info("Worker") { "running on ${Thread.currentThread().name}" }
      KMPLogger.warn("Worker") { "done" }
    }
  }

  private fun showLines() {
    output.text = InAppTree.snapshot().joinToString("\n").ifEmpty { "Warnings and errors appear here." }
  }

  private fun LinearLayout.addButton(label: String, onClick: () -> Unit) {
    addView(Button(context).apply {
      text = label
      setOnClickListener { _: View -> onClick() }
    })
  }
}
