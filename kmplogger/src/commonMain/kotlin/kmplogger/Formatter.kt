package kmplogger

import kotlin.math.floor
import kotlin.math.pow

/**
 * Formats [format] with printf-style specifiers using only common code.
 *
 * Supported: `%s`, `%d`, `%f`, `%x`, `%X`, `%b`, `%c`, `%%`, `%n`, with the flags `-`
 * (left-justify) and `0` (zero-pad), a width, and a precision, for example `%-8s`, `%05d` or
 * `%.2f`. Precision truncates `%s` and sets the decimals of `%f` (default 6).
 *
 * `%f` rounds half up and supports values below about 9e18 (above that, only whole numbers
 * are exact, so the digits are printed as is).
 *
 * Width and precision are limited to [MAX_WIDTH], so a format such as `%2000000000s` cannot
 * use up memory.
 *
 * Throws [IllegalArgumentException] for malformed formats, unknown conversions, missing
 * arguments, arguments of the wrong type, and a width or precision above [MAX_WIDTH]. Extra
 * arguments are ignored.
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
      // Checked per digit, so the value never overflows.
      require(width <= MAX_WIDTH) { "Width above $MAX_WIDTH: $format" }
      i++
    }
    var precision = -1
    if (i < format.length && format[i] == '.') {
      i++
      precision = 0
      require(i < format.length && format[i].isAsciiDigit()) { "Missing precision: $format" }
      while (i < format.length && format[i].isAsciiDigit()) {
        precision = precision * 10 + (format[i] - '0')
        require(precision <= MAX_WIDTH) { "Precision above $MAX_WIDTH: $format" }
        i++
      }
    }
    require(i < format.length) { "Format ends with '%': $format" }

    val conversion = format[i++]
    when (conversion) {
      '%' -> out.append(pad("%", width, left, zero = false))
      'n' -> out.append('\n')
      's' -> {
        require(!zero) { "Flag '0' is not valid for %s" }
        val arg = args.nextOrThrow(nextArg++, conversion)
        val text = arg.toString()
        out.append(pad(if (precision >= 0) text.take(precision) else text, width, left, false))
      }
      'd' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        out.append(pad(formatInteger(arg), width, left, zero))
      }
      'f' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        out.append(pad(formatDecimal(arg, if (precision >= 0) precision else 6), width, left, zero))
      }
      'x', 'X' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        val hex = formatHex(arg)
        out.append(pad(if (conversion == 'X') hex.uppercase() else hex, width, left, zero))
      }
      'b' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        val text = (arg as? Boolean ?: (arg != null)).toString()
        out.append(pad(if (precision >= 0) text.take(precision) else text, width, left, false))
      }
      'c' -> {
        val arg = args.nextOrThrow(nextArg++, conversion)
        val text = when (arg) {
          null -> "null"
          is Char -> arg.toString()
          is Int -> arg.toChar().toString()
          else -> throw IllegalArgumentException("%c needs a char, got ${arg::class.simpleName}")
        }
        out.append(pad(text, width, left, zero = false))
      }
      else -> throw IllegalArgumentException("Unknown conversion '%$conversion'")
    }
  }
  return out.toString()
}

/** Largest width or precision a format may use. */
internal const val MAX_WIDTH: Int = 1000

/**
 * Like [formatMessage], but never throws an exception. When formatting fails, returns the format
 * followed by the arguments, for example `bad %q [1, 2]`, so the call is still logged. This also
 * covers an argument whose `toString()` throws. That argument is shown by its class name.
 */
internal fun safeFormatMessage(format: String, args: Array<out Any?>): String =
  try {
    formatMessage(format, args)
  } catch (e: Exception) {
    format + " " + args.joinToString(", ", "[", "]") { safeToString(it) }
  }

private fun safeToString(arg: Any?): String =
  try {
    arg.toString()
  } catch (e: Exception) {
    "<${arg?.let { it::class.simpleName } ?: "null"}: toString() threw ${e::class.simpleName}>"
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

/** Hex digits of an integer. Negative values use two's complement of their own width. */
private fun formatHex(arg: Any?): String = when (arg) {
  null -> "null"
  is Byte -> arg.toUByte().toString(16)
  is Short -> arg.toUShort().toString(16)
  is Int -> arg.toUInt().toString(16)
  is Long -> arg.toULong().toString(16)
  else -> throw IllegalArgumentException("%x needs an integer, got ${arg::class.simpleName}")
}

private fun formatDecimal(arg: Any?, precision: Int): String {
  val value = when (arg) {
    null -> return "null"
    is Double -> arg
    is Float -> arg.toDouble()
    else -> throw IllegalArgumentException("%f needs a float, got ${arg::class.simpleName}")
  }
  if (value.isNaN()) return "NaN"
  if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"

  val negative = value < 0 || (value == 0.0 && 1.0 / value < 0)
  val abs = if (negative) -value else value
  val scaled = floor(abs * 10.0.pow(precision) + 0.5)
  val digits = if (scaled < 9.0e18) {
    scaled.toLong().toString().padStart(precision + 1, '0')
  } else {
    require(abs < 9.0e18) { "%f value too large: $value" }
    abs.toLong().toString() + "0".repeat(precision)
  }
  val whole = digits.substring(0, digits.length - precision)
  val body = if (precision == 0) whole else whole + "." + digits.substring(digits.length - precision)
  return if (negative) "-$body" else body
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
