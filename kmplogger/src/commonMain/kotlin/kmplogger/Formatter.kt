package kmplogger

/**
 * Formats [format] with printf-style specifiers using only common code.
 *
 * Supported: `%s`, `%d`, `%%`, `%n`, with the flags `-` (left-justify) and `0` (zero-pad)
 * and a width, for example `%-8s` or `%05d`.
 *
 * Throws [IllegalArgumentException] for malformed formats, unknown conversions, missing
 * arguments, and arguments of the wrong type. Extra arguments are ignored.
 */
internal fun formatMessage(format: String, args: Array<out Any?>): String {
  val out = StringBuilder()
  var i = 0
  var nextArg = 0
  while (i < format.length) {
    val c = format[i++]
    if (c != '%') {
      out.append(c)
      continue
    }

    var left = false
    var zero = false
    while (i < format.length && (format[i] == '-' || format[i] == '0')) {
      if (format[i] == '-') left = true else zero = true
      i++
    }
    var width = 0
    while (i < format.length && format[i].isAsciiDigit()) {
      width = width * 10 + (format[i] - '0')
      i++
    }
    require(i < format.length) { "Format ends with '%': $format" }

    val conversion = format[i++]
    when (conversion) {
      '%' -> out.append(pad("%", width, left, zero = false))
      'n' -> out.append('\n')
      's' -> {
        require(!zero) { "Flag '0' is not valid for %s" }
        val arg = args.nextOrThrow(nextArg++, conversion)
        out.append(pad(arg.toString(), width, left, zero = false))
      }
      'd' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        out.append(pad(formatInteger(arg), width, left, zero))
      }
      else -> throw IllegalArgumentException("Unknown conversion '%$conversion'")
    }
  }
  return out.toString()
}

private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'

private fun Array<out Any?>.nextOrThrow(index: Int, conversion: Char): Any? {
  require(index < size) { "Missing argument for '%$conversion'" }
  return this[index]
}

private fun formatInteger(arg: Any?): String = when (arg) {
  null -> "null"
  is Byte, is Short, is Int, is Long -> arg.toString()
  else -> throw IllegalArgumentException("%d needs an integer, got ${arg::class.simpleName}")
}

/** Pads [body] to [width]. Zero padding goes after a leading minus sign. */
private fun pad(body: String, width: Int, left: Boolean, zero: Boolean): String {
  if (body.length >= width) return body
  val fill = width - body.length
  return when {
    left -> body + " ".repeat(fill)
    zero && body != "null" ->
      if (body.startsWith("-")) "-" + "0".repeat(fill) + body.substring(1)
      else "0".repeat(fill) + body
    else -> " ".repeat(fill) + body
  }
}
