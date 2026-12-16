# Building a Timber-style logger for Kotlin Multiplatform

Draft for dev.to or Medium. Add the screenshots, check every claim against the code, then publish.

---

Timber made Android logging pleasant: plant a tree once, log from anywhere. When I moved code into Kotlin Multiplatform, I wanted the same thing in shared code, with each platform's native log output. I couldn't find one that did what I wanted, so I wrote KMPLogger.

## What it looks like

```kotlin
KMPLogger.plant(KMPLogger.DebugTree())

KMPLogger.info { "User signed in" }
KMPLogger.warn("Net") { "Retrying in ${delay}ms" }
KMPLogger.error(throwable = e) { "Sync failed" }
```

On Android this goes to logcat. On iOS it goes to `os_log`, so it shows up in the Xcode console and in Console.app.

## Design choices

**Lazy messages.** The message is a lambda. It runs only if some planted tree will log the call, so a release build with no `DebugTree` pays nothing for building strings.

**Format strings that never throw.** `KMPLogger.debug("Net", null, "%s took %d ms", "sync", 42)` supports `%s %d %f %x %b %c` with width and precision. A bad format, a wrong argument count, or an argument whose `toString()` throws doesn't crash the app. The call logs the format followed by the arguments. A logger that can crash your app is a bad logger.

**Trees.** Like Timber, you can plant several trees. Add a tree that sends warnings and errors to your crash reporter and keep `DebugTree` for debug builds. Trees can be planted and removed at runtime from any thread.

**Tag from the calling class.** With no tag, `DebugTree` reads the call stack and uses the class name. This costs time on each untagged call, so pass a tag in hot paths. On iOS it needs debug symbols, and release builds without them fall back to a default tag.

**Java and Swift.** The API can be called from Java, and the library ships as an XCFramework through Swift Package Manager for iOS apps that don't use Gradle.

## Things that were harder than expected

- **Platform differences.** Android splits long messages (logcat truncates them), and tags are limited to 23 characters before API 26. iOS has no such limits, but maps priorities to `os_log` levels. The README has a table of these differences.
- **Privacy on iOS.** `os_log` redacts dynamic strings by default. `DebugTree` marks messages public, so anything you log is readable in Console.app. The README says to plant it only in debug builds.
- **API stability.** The build checks the public API against a stored dump (Kotlin ABI validation), so an accidental change fails the build.

## Try it

```kotlin
commonMain.dependencies { implementation("io.github.vinodkumarnalla:kmplogger:0.1.2") }
```

Repo: https://github.com/vinodkumarnalla/kmplogger
API docs: https://vinodkumarnalla.github.io/kmplogger/

It is early (0.1.x). I'd like feedback on the API, and there are open `good first issue` and `help wanted` tasks, including a JVM target.
