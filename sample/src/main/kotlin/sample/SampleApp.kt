package sample

import android.app.Application
import kmplogger.KMPLogger

class SampleApp : Application() {
  override fun onCreate() {
    super.onCreate()
    // Logcat output, tagged with the calling class when a call has no tag.
    KMPLogger.plant(KMPLogger.DebugTree())
    // Keeps warnings and errors for the on-screen log.
    KMPLogger.plant(InAppTree)
    KMPLogger.info("SampleApp") { "Planted ${KMPLogger.treeCount} trees" }
  }
}
