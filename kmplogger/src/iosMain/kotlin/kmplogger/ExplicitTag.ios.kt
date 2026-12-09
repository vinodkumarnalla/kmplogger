package kmplogger

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
internal actual class ExplicitTag {
  private val holder = AtomicReference<String?>(null)

  actual fun set(tag: String?) {
    holder.store(tag)
  }

  actual fun take(): String? = holder.exchange(null)
}
