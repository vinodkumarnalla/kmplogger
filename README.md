# KMPLogger

A small, extensible logger for Kotlin Multiplatform. It targets Android and iOS (`iosArm64`, `iosSimulatorArm64`, `iosX64`).

- Lazy messages: the message lambda only runs when a tree will log it.
- Printf-style formatting that never throws.
- Several trees at once, planted and removed at runtime, safe from any thread.
- `DebugTree` writes to logcat on Android and to `os_log` on iOS, and tags calls with the calling class.
- Usable from Java.

API reference: https://vinodkumarnalla.github.io/kmplogger/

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

Format strings support `%s %d %f %x %X %b %c %%` and `%n`, with width, precision, and the `-` and `0` flags. A malformed format or the wrong number of arguments never throws. The call logs the format followed by the arguments. With no arguments the format is logged as is, so `"100%"` is safe.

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

Releases go to Maven Central through the Central Portal. One-time setup:

1. Sign in at https://central.sonatype.com with the GitHub account. This verifies the `io.github.vinodkumarnalla` namespace.
2. Generate a user token on the Account page.
3. Create a GPG key and send the public key to `keyserver.ubuntu.com`.
4. Add these to `~/.gradle/gradle.properties` (never to the repo):

   ```
   mavenCentralUsername=<token username>
   mavenCentralPassword=<token password>
   signingInMemoryKey=<output of gpg --export-secret-keys --armor KEY_ID, newlines as \n>
   signingInMemoryKeyPassword=<key passphrase>
   ```

Each release:

1. Set `VERSION_NAME` in `gradle.properties` and move the `Unreleased` changelog entries under that version.
2. Run `gradle :kmplogger:publishToMavenLocal` and check `~/.m2/repository/io/github/vinodkumarnalla`.
3. Run `gradle :kmplogger:publishAndReleaseToMavenCentral` on a Mac with Xcode, because the iOS targets need it. Use `publishToMavenCentral` instead to check the upload on central.sonatype.com before releasing it there.
4. Tag the commit: `git tag v<version> && git push origin v<version>`.

A published version can't be changed or removed.

## License

Apache 2.0. See `LICENSE`.
