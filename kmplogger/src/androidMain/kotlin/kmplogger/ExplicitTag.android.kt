package kmplogger

internal actual class ExplicitTag {
  private val holder = ThreadLocal<String?>()

  actual fun set(tag: String?) {
    holder.set(tag)
  }

  actual fun take(): String? {
    val tag = holder.get()
    holder.remove()
    return tag
  }
}
