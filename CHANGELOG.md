# Changelog

## Unreleased

## 0.1.2 (2026-12-15)

- Formatter limits width and precision to 1000 and falls back to the format and arguments instead of running out of memory on a format such as `%2000000000s`. An argument whose `toString()` throws no longer escapes the format overloads.
- README: privacy guidance for `DebugTree`.

## 0.1.1 (2026-12-15)

- Release workflow: tests, Maven Central upload, Swift package tag and GitHub release from one manual run.
- Swift Package Manager support: `KMPLoggerKit` XCFramework for iOS 15 and later, with `Package.swift` and packaging scripts.
- API reference built with Dokka and published to GitHub Pages. The Maven javadoc jars now contain it.

## 0.1.0 (2026-12-15)

First release.

- Project skeleton for Android and iOS.
- `Priority` constants and abstract `KMPLogger.Tree` with `log(priority, tag, message, t)`.
- Level functions `verbose/debug/info/warn/error/assert` taking an optional `tag` and a lazy `message` lambda.
- Throwable support. Level functions take an optional `throwable`, and `message` is optional. The stack trace is appended to the message, or logged alone.
- Public `log(priority, tag, throwable, message)` for a runtime priority. Level functions delegate to it.
- Overridable `isLoggable(tag, priority)`. The message lambda is not evaluated when it returns false.
- One-time `tag(String)` on `Tree`. It applies to the next call only. Thread-local on Android, atomic on iOS.
- Common printf-style formatter with `%s`, `%d`, `%%`, `%n`, width and the `-` and `0` flags.
- Format overloads `level(tag, throwable, format, vararg args)` and `log(priority, tag, throwable, format, vararg args)`. Formatting only runs when the call is loggable.
- Formatter adds `%f`, `%x`, `%X`, `%b`, `%c` and precision. Malformed formats and mismatched arguments never throw; the call logs the format followed by the arguments.
- Loggers basics: `plant`, `uproot`, `uprootAll`, `forest()` and `treeCount`. `uproot` throws if the tree is not planted.
- Thread-safe `plant`/`uproot` using a compare-and-set copy-on-write list. Readers get a consistent snapshot without locking.
- `KMPLogger` forwards every level function, `log` overload and `tag(String)` to all planted trees. Adds `plant(vararg)`. Each tree still filters with its own `isLoggable`.
- `asTree()` returns a `Tree` that forwards to all planted trees, without formatting twice. Planting it is rejected.
- `internal expect fun platformLog` with Android (`Log.println`) and iOS (`NSLog`) actuals. Adds `KMPLogger.DebugTree`, which writes through it under a default tag.
- Android output splits messages longer than 4000 characters at newlines, cutting single lines that are still too long.
- iOS output uses `os_log` through a small cinterop wrapper. Priorities map to debug, info, default, error and fault types, the tag is the category, and `AppleLogging.subsystem` sets the subsystem (default: bundle identifier).
- `DebugTree` tags calls that have no tag with the name of the calling class on Android. The tag is resolved before `isLoggable`, and through `KMPLogger` and `asTree()`. Without a caller it uses `DEFAULT_TAG`.
- Tag cleanup. Anonymous class suffixes (`Foo$1$2`) and lambda classes are removed from inferred tags, and `DebugTree.createStackElementTag(className)` can be overridden. Returning `null` uses `DEFAULT_TAG`.
- On Android before API 26, tags are cut to 23 characters before they reach `Log`. Newer versions keep the full tag.
- `DebugTree` infers the calling class on iOS by reading Kotlin/Native stack frames. This needs debug symbols. Without them, or when no class is found, it uses `DEFAULT_TAG` and never throws.
- Java interop: `@JvmStatic` on the `KMPLogger` entry points and `@JvmOverloads` on the lambda overloads, with a Java test. Public API dumps in `kmplogger/api`, checked by `gradle :kmplogger:checkLegacyAbi`.
- README with usage, platform behaviour and known limits.
- Sample apps: Android in `sample/`, iOS in `sample-ios/` with `sample-shared/`.
- Maven Central publishing setup for `io.github.vinodkumarnalla:kmplogger`, with POM metadata, sources and javadoc jars, and signing. Fixes the shared iOS source set not seeing the `os_log` bindings.
