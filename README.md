# KMPLogger

[![Maven Central](https://img.shields.io/maven-central/v/io.github.vinodkumarnalla/kmplogger)](https://central.sonatype.com/artifact/io.github.vinodkumarnalla/kmplogger)
[![License](https://img.shields.io/github/license/vinodkumarnalla/kmplogger)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS-brightgreen)
[![Swift Package Manager](https://img.shields.io/badge/SwiftPM-compatible-orange?logo=swift&logoColor=white)](#swift-package-manager)

**Timber for Kotlin Multiplatform.** Plant a tree, log from shared code, and get logcat on Android and `os_log` on iOS.

A small, extensible logger for Kotlin Multiplatform. It targets Android and iOS (`iosArm64`, `iosSimulatorArm64`, `iosX64`).

```kotlin
KMPLogger.plant(KMPLogger.DebugTree())
KMPLogger.info { "User signed in" }   // tagged with the calling class, lazy, thread-safe
```

- Lazy messages: the message lambda only runs when a tree will log it.
- Printf-style formatting that never throws.
- Several trees at once, planted and removed at runtime, safe from any thread.
- `DebugTree` writes to logcat on Android and to `os_log` on iOS, and tags calls with the calling class.
- Usable from Java.

API reference: https://vinodkumarnalla.github.io/kmplogger/

## Why KMPLogger

If you know [Timber](https://github.com/JakeWharton/timber), the API is the same idea in common code. Compared with other KMP loggers:

| | KMPLogger | Typical KMP logger |
|---|---|---|
| Timber-style `plant` / `Tree` API | Yes | Varies |
| Message lambda runs only when a tree logs it | Yes | Varies |
| Format strings that never throw | Yes | Rarely |
| Tag inferred from calling class | Yes | Usually manual |
| Native `os_log` on iOS and logcat on Android | Yes | Varies |
| Callable from Java and Swift | Yes | Varies |

## Installation

KMPLogger is on Maven Central as `io.github.vinodkumarnalla:kmplogger`. Add `mavenCentral()` to your repositories if it is not there already.

```kotlin
// build.gradle.kts of a Kotlin Multiplatform module
kotlin {
  sourceSets {
    commonMain.dependencies { implementation("io.github.vinodkumarnalla:kmplogger:0.1.0") }
  }
}

// or in an Android-only module
dependencies { implementation("io.github.vinodkumarnalla:kmplogger:0.1.0") }
```

### Swift Package Manager

For iOS apps that don't use Gradle. Requires iOS 15 or later.

In Xcode choose **File > Add Package Dependencies**, enter `https://github.com/vinodkumarnalla/kmplogger` and pick a version. Or, in `Package.swift`:

```swift
.package(url: "https://github.com/vinodkumarnalla/kmplogger", from: "0.1.1"),
// in your target:
.product(name: "KMPLoggerKit", package: "kmplogger"),
```

Swift Package Manager support starts with 0.1.1. Version 0.1.0 is only on Maven Central.

## Usage

Plant a tree once at startup, then log from anywhere:

```kotlin
import kmplogger.KMPLogger

KMPLogger.plant(KMPLogger.DebugTree())

KMPLogger.info { "User signed in" }
KMPLogger.warn("Net") { "Retrying in ${delay}ms" }
KMPLogger.error(throwable = e) { "Sync failed" }
KMPLogger.debug("Net", null, "%s took %d ms", "sync", 42)
```

Levels are `verbose`, `debug`, `info`, `warn`, `error` and `assert`. Each takes an optional `tag`, an optional `throwable`, and either a message lambda or a format string with arguments. `KMPLogger.log(priority, ...)` takes the priority at runtime. Priority values are in `Priority` and match `android.util.Log`.

When a throwable is given, its stack trace is appended to the message after a newline. A call with no message and no throwable logs nothing.

### Tags

- A tag passed to the call is used as is.
- `KMPLogger.tag("Checkout").info { "..." }` sets a one-time tag for the next call on each planted tree.
- With no tag, `DebugTree` uses the name of the calling class. Anonymous class and lambda suffixes are removed. Override `createStackElementTag(className)` to change this. If no class is found it uses `DebugTree.DEFAULT_TAG`.

### Formatting

Format strings support `%s %d %f %x %X %b %c %%` and `%n`, with width, precision, and the `-` and `0` flags. A malformed format, the wrong number of arguments, a width or precision above 1000, or an argument whose `toString()` throws never throws. The call logs the format followed by the arguments. With no arguments the format is logged as is, so `"100%"` is safe.

### Custom trees

```kotlin
class CrashReportingTree : KMPLogger.Tree() {
  override fun isLoggable(tag: String?, priority: Int): Boolean = priority >= Priority.WARN

  override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
    CrashReporter.record(tag, message, t)
  }
}

KMPLogger.plant(KMPLogger.DebugTree(), CrashReportingTree())
```

`isLoggable` runs before the message lambda, so filtered calls cost nothing. Use `KMPLogger.uproot(tree)` and `KMPLogger.uprootAll()` to remove trees, and `KMPLogger.forest()` and `KMPLogger.treeCount` to inspect them.

`KMPLogger.asTree()` returns a `Tree` that forwards to every planted tree. Pass it to code that takes a `Tree`, or swap it in tests. It cannot be planted.

### Java

```java
KMPLogger.plant(new KMPLogger.DebugTree());
KMPLogger.info("Net", null, () -> "connected");
KMPLogger.error("Net", null, "%s failed %d times", "sync", 3);
```

### Swift

The Kotlin API is used from Swift through `KMPLogger.companion`. Kotlin default arguments are not available in Swift, so pass `nil` for the ones you don't need:

```swift
import KMPLoggerKit

KMPLogger.companion.plant(tree: KMPLogger.DebugTree())
AppleLogging.shared.subsystem = "com.example.app"

KMPLogger.companion.info(tag: "Net", throwable: nil, message: { "connected" })
KMPLogger.companion.tag(tag: "Checkout").warn(tag: nil, throwable: nil, message: { "retrying" })
```

A custom tree subclasses `KMPLogger.Tree` and overrides `log(priority:tag:message:t:)`, and optionally `isLoggable(tag:priority:)`. Format overloads take a `KotlinArray`, so string interpolation in the message closure is simpler from Swift.

## Platform behaviour

| | Android | iOS |
|---|---|---|
| Output | `Log.println` | `os_log` |
| Priority mapping | Same values as `Log` | verbose and debug: debug, info: info, warn: default, error: error, assert: fault |
| Tag | Log tag. Cut to 23 characters before API 26 | `os_log` category |
| Long messages | Split at newlines, then every 4000 characters | Written as is |
| One-time tag (`tag()`) | Per thread | Shared by all threads |
| Tag from calling class | Real stack frames | Kotlin/Native stack frames. Needs debug symbols |

On iOS the subsystem is `AppleLogging.subsystem`. When it is `null` the bundle identifier is used, or `kmplogger` if there is none.

### Privacy

`DebugTree` writes every message in full. On iOS messages are marked public, so they are not redacted in Console.app or in diagnostic reports. On Android anyone with `adb` access can read logcat. Other apps can't read either log.

- Plant `DebugTree` only in debug builds. In release builds, plant a tree that filters with `isLoggable` or sends only what you need to a crash reporter.
- Don't log passwords, tokens, or personal data at any level.
- Pass untrusted text as an argument or inside the message lambda, never as the format string.

### Known limits

- On iOS, release builds without debug symbols have no class names in stack frames. `DebugTree` then uses `DEFAULT_TAG`. Pass a tag explicitly if you need one.
- On iOS, a call from a top-level function (not inside a class) gets no inferred tag.
- Inferring the tag reads the call stack, which costs time on every untagged call. Pass a tag in hot paths.

## Sample apps

Both samples plant a `DebugTree` and a custom tree that shows warnings and errors on screen. Buttons log every level, formatted messages, exceptions, tags, a long message and a call from a background thread. The iOS sample also logs through `asTree()` and sets `AppleLogging.subsystem`.

- Android: `sample/`. Run `gradle :sample:installDebug` with a device attached, and watch `adb logcat`.
- iOS: `sample-ios/` (SwiftUI) on top of the Kotlin module `sample-shared/`. Install [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen`), run `xcodegen generate` in `sample-ios/`, open `SampleApp.xcodeproj` and run. Xcode builds the Kotlin framework with Gradle. View output in the Xcode console or in Console.app by filtering on the subsystem `io.github.vinodkumarnalla.kmplogger.sample`.

## Development

```
gradle :kmplogger:testAndroidHostTest
gradle :kmplogger:iosSimulatorArm64Test    # needs Xcode
gradle :kmplogger:checkLegacyAbi           # fails when the public API changed
gradle :kmplogger:updateLegacyAbi          # accept an intended API change
gradle :kmplogger:dokkaGeneratePublicationHtml   # API docs in kmplogger/build/dokka/html
scripts/build-xcframework.sh gradle          # XCFramework zip for Swift Package Manager, prints its checksum
```

See `docs/system-design.html` for the design.

## Releasing

Releases are made by the **Release** GitHub Actions workflow. It reads the version from `VERSION_NAME` in `gradle.properties`, then:

1. Runs the Android and iOS tests and the API check.
2. Uploads to Maven Central.
3. Builds the `KMPLoggerKit` XCFramework.
4. Tags `v<version>` on a commit whose `Package.swift` points at that XCFramework.
5. Creates the GitHub release with the XCFramework zip and the changelog section as notes.

Each release:

1. Open a PR that sets `VERSION_NAME` in `gradle.properties` and renames the changelog's `## Unreleased` entries to `## <version> (<date>)`. Merge it.
2. On GitHub, go to **Actions > Release > Run workflow** and run it on `main`.
   - With **Release on Maven Central automatically** off (the default), the workflow only uploads. Open **View Deployments** on https://central.sonatype.com and click **Publish**.
   - With it on, the version is released straight away.
3. The version is on Maven Central within about 30 minutes.

The workflow stops before doing anything if the tag already exists or the changelog has no section for the version. A published version can't be changed or removed.

The credentials are secrets of the `release` environment (Settings > Environments > release), which only `main` can use: `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD` (Central Portal user token), `SIGNING_KEY` (output of `gpg --export-secret-keys --armor KEY_ID` with the header, footer and checksum lines removed, joined into one line) and `SIGNING_KEY_PASSWORD`. The public key must be on `keyserver.ubuntu.com`.

To release from your own Mac instead, put the same four values in `~/.gradle/gradle.properties` as `mavenCentralUsername`, `mavenCentralPassword`, `signingInMemoryKey` and `signingInMemoryKeyPassword`, and run `gradle :kmplogger:publishToMavenCentral`. That publishes the Maven artifacts only, not the Swift package.

## Contributing

Issues and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md). Questions and ideas go in [Discussions](https://github.com/vinodkumarnalla/kmplogger/discussions). If KMPLogger is useful to you, a star helps other people find it.

## License

Apache 2.0. See `LICENSE`.
