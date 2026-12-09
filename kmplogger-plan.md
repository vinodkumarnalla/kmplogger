# KMPLogger: Kotlin Multiplatform logging library

The library is named **KMPLogger**. Package: `kmplogger`. Artifact ID: `kmplogger`. Maven group: `io.github.vinodkumarnalla`.

## 1. Reference design

| Area | File | Size | Notes |
|---|---|---|---|
| Public API (expect) | common API file | 111 lines | Already `expect class`. Only `Tree`, `Forest` and `tag/plant/uproot/uprootAll/forest/treeCount` are common. |
| Implementation | Android implementation file | 486 lines | All logic lives here and uses Android `Log`, `ThreadLocal`, `synchronized`, `String.format`, `StackTraceElement`, `Pattern`. |
| Tests | ~37 Kotlin unit tests, 1 Java interop test | | Robolectric-based. |
| Lint | Lint module (one detector, 933 lines; 1995 lines of tests) | | 8 Android Lint rules. |
| Sample | Sample app | | `DebugTree` and a `CrashReportingTree` example. |
| Build/release | Gradle, ABI validation (`.api` dump), Dokka, Maven publish, consumer keep rules | | |

### Complete feature inventory (every item must be covered)

**Tree API**
1. Level methods `v/d/i/w/e/wtf`, each in 3 overloads: `(message, vararg args)`, `(t, message, vararg args)`, `(t)`.
2. `log(priority, ...)` in the same 3 overloads.
3. `isLoggable(tag, priority)` and the deprecated `isLoggable(priority)` bridge.
4. `formatMessage(message, args)` (overridable; default is `String.format`).
5. Abstract `log(priority, tag, message, t)`.
6. `prepareLog` rules:
   - Consume the one-time tag even if the message is not loggable.
   - Null or empty message with no throwable is swallowed.
   - Null or empty message with a throwable logs the stack trace.
   - Format only if `args` is non-empty (so `"100%"` with no args is not formatted).
   - Message and throwable are joined as `message + "\n" + stackTrace`.
7. Stack trace string built manually (so `UnknownHostException` is not hidden).
8. Per-tree thread-local explicit tag (`explicitTag`).

**Forest (static facade)**
9. Forwards every logging method to all planted trees.
10. `tag(String)` sets the explicit tag on every tree and returns the Forest.
11. `plant(tree)` and `plant(vararg)`: reject planting Forest into itself, reject nulls (Java callers).
12. `uproot(tree)`: throws if the tree is not planted. `uprootAll()`.
13. `forest()` returns an unmodifiable copy. `treeCount`.
14. `asTree()` for injection and testing.
15. Thread safety: lock on writes, volatile array snapshot on reads (copy-on-write).
16. Forest's own `log(priority, tag, message, t)` throws `AssertionError`.
17. Recursion safety (test `recursion`: a tree that logs through the facade from inside `log`).

**DebugTree**
18. Tag inferred from the call-site class: first stack frame outside `KMPLogger`, `Forest`, `Tree` and `DebugTree`.
19. Strips anonymous-class suffix (`Foo$1$2` becomes `Foo`) and handles SAM lambda classes.
20. `createStackElementTag(element)` is overridable.
21. Tag truncation to 23 chars on Android API < 26.
22. Output chunking: 4000-char limit, split on newlines first, then by length.
23. `Log.wtf` for ASSERT, `Log.println` otherwise.

**Tooling and extras**
24. Lint rules: `LogNotKMPLogger`, `StringFormatInKMPLogger`, `ThrowableNotAtBeginning`, `BinaryOperationInKMPLogger`, `KMPLoggerArgCount`, `KMPLoggerArgTypes`, `KMPLoggerTagLength`, `KMPLoggerExceptionLogging`.
25. Java interop (`@JvmStatic`, `@JvmName`) and Java test.
26. Binary API validation, consumer keep rules, Dokka, Maven publishing, CI.
27. Sample app, README, CHANGELOG.

## 2. KMP problem map (what is not common-code friendly)

| JVM/Android dependency | Common replacement | Per-platform work |
|---|---|---|
| `android.util.Log` constants | Own `Priority`/`LogLevel` int constants with the same values (2..7) | none |
| `android.util.Log.println/wtf` | `expect fun platformLog(priority, tag, message)` | Android `Log`; iOS/macOS `os_log` or `NSLog`; JVM `System.Logger` or stdout; JS and Wasm `console.*`; Linux and mingw `println`/stderr |
| `String.format` | Not needed. Callers use string templates and lazy message lambdas | none |
| `ThreadLocal<String>` | Not needed. Tags are a per-call parameter | none |
| `synchronized`, `@Volatile` | `kotlinx-atomicfu` (`atomic` + CAS copy-on-write list) | none |
| `StackTraceElement` + `Throwable().stackTrace` | Common abstraction `CallSite(className)` | JVM/Android: real frames. Native: `getStackTrace()` returns address strings, so best-effort symbol parse. JS: parse `Error().stack`, unreliable when minified. Wasm: no tag inference |
| `Pattern` (regex) | `kotlin.text.Regex` | none |
| `PrintWriter/StringWriter` | `Throwable.stackTraceToString()` | JVM variant kept to preserve the `UnknownHostException` behaviour |
| `@NonNls` | drop (JetBrains annotation) | none |
| Android Lint | Android-only module, plus an optional detekt rule set | no KMP lint equivalent |

Decisions to confirm on Day 1:
- Targets: `android`, `jvm`, `iosArm64/iosSimulatorArm64/iosX64`, `macosArm64/X64`, `js(IR)`, `wasmJs`, `linuxX64`, `mingwX64`, optionally `tvos/watchos`.
- API shape: `KMPLogger.plant(...)`, `KMPLogger.d(...)`, `KMPLogger.DebugTree`.
- Because `expect/actual` classes are awkward, all logic goes in **commonMain** and only small `internal expect` functions go in platform sets.
- Licence: Apache 2.0 (`LICENSE`).

## 3. Daily plan (one feature per day)

Each day ends with: tests passing on JVM plus at least one native target, a commit, and a one-line CHANGELOG entry. Tests are written against a common `TestTree` that records calls (no Robolectric).

### Phase 0: Foundation
- **Day 1: Project skeleton.** Gradle KMP project with version catalog, all targets, Kotlin 2.x, `kotlin-test`, `.editorconfig`, LICENSE and NOTICE, GitHub Actions CI that runs Android tests on Linux and iOS simulator tests on macOS. Empty `KMPLogger` placeholder class that compiles on every target.
- **Day 2: Priority constants and `Tree` skeleton.** `Priority` values 2..7 (VERBOSE, DEBUG, INFO, WARN, ERROR, ASSERT). Abstract `Tree` with only `log(priority, tag, message, t)`. Test: a subclass receives what is passed.

### Phase 1: Tree core
- **Day 3: Level functions** `verbose/debug/info/warn/error/assert(tag: String? = null, message: () -> String)`. The message is a lambda, so callers use string templates and no printf-style formatting exists. Empty messages are swallowed. Tests: priority mapping, tag passthrough, empty message, templates.
- **Day 4: Throwable support.** Add an optional `throwable: Throwable? = null` parameter and make the message lambda optional so `error(throwable = e)` works. Message and stack trace join as `message + "\n" + trace`; a throwable alone logs the trace. Tests: message with exception, exception only, empty message with and without exception.
- **Day 5: `log(priority, tag, throwable, message)`** public entry for a runtime priority. Level functions delegate to it. Test `logAtSpecifiedPriority`.
- **Day 6: `isLoggable(tag, priority)`** overridable filter. The message lambda is evaluated only when it returns true. Tests: priority filter, tag filter, lambda not evaluated when filtered out.
- **Day 7: One-time `tag(String)`.** Applies to the next call on the tree, then clears. A tag passed to the call wins. Thread-local on Android, atomic on iOS. Tests: applies once, call tag wins, cleared when filtered, thread isolation (Android host test).

### Phase 2: Formatter
- **Day 8: Formatter core.** Common-code printf-style `%s %d %% %n` with width and the `-` and `0` flags.
- **Day 9: Formatted overloads.** `level(tag, throwable, format, vararg args)` and `log(priority, tag, throwable, format, vararg args)`. Formatting runs only when loggable. No arguments means the format is logged as is.
- **Day 10: Formatter completion.** `%f %x %X %b %c`, precision, and a non-throwing fallback (format followed by the arguments).

### Phase 3: Forest
- **Day 11: Forest basics.** `plant`, `uproot`, `uprootAll`, `forest()`, `treeCount`. Tests `treeCount`, `forestReturnsAllPlanted`, `uprootThrowsIfMissing`, `uprootRemovesTree`, `uprootAllRemovesAll`.
- **Day 12: Thread safety.** atomicfu copy-on-write snapshot. Concurrent plant/log stress test on JVM and Native.
- **Day 13: Forest forwarding.** Every level function and `log` forwarded to every tree. `plant(vararg)`, null and self-plant rejection, `Forest.log(...)` throws. Test `recursion`.
- **Day 14: `asTree()`** for injection and testing. The per-call `tag` parameter replaces the one-time tag.

### Phase 4: Platform logging output
- **Day 15: Platform output contract and JVM `DebugTree` output.** `internal expect fun platformLog(...)`, stdout/`System.Logger` actual.
- **Day 16: Android output.** `Log.println` / `Log.wtf`, 4000-char chunking (newline split first), `Log.getStackTraceString` avoidance. Tests `chunkAcrossNewlinesAndLimit`, `logsUnknownHostExceptions` (Robolectric or instrumented, androidUnitTest only).
- **Day 17: Apple output** (iOS, macOS, tvOS, watchOS): `os_log` with level mapping, subsystem option.
- **Day 18: JS and Wasm output:** `console.debug/info/warn/error/log` mapping.
- **Day 19: Linux and mingw output:** stderr/stdout writer with level prefix.

### Phase 5: DebugTree
- **Day 20: Call-site discovery on JVM/Android.** First frame not in ignore list. Test `debugTreeTagGeneration`.
- **Day 21: Tag cleanup.** Anonymous `$1$2` stripping, SAM-lambda class names, overridable `createStackElementTag`. Tests `debugTreeTagGenerationStripsAnonymous*`, `debugTreeCanAlterCreatedTag`, `debugTreeGeneratedTagIsLoggable`.
- **Day 22: Android tag length** (23 chars below API 26). Tests `debugTreeTagTruncation`, `debugTreeTagNoTruncation`.
- **Day 23: DebugTree on Native.** Parse symbolicated frames. Document limits (needs debug symbols). Fallback: null tag, and no crash.
- **Day 24: DebugTree on JS/Wasm.** Parse `Error().stack`. Document minification limits. Fallback to a configurable default tag.

### Phase 6: Tooling and release
- **Day 25: Lint part 1 (Android only).** Add `LogNotKMPLogger`, `StringFormatInKMPLogger`, `BinaryOperationInKMPLogger`, `ThrowableNotAtBeginning` and tests.
- **Day 26: Lint part 2.** Add `KMPLoggerArgCount`, `KMPLoggerArgTypes`, `KMPLoggerTagLength`, `KMPLoggerExceptionLogging`. Optional detekt rule set for non-Android targets, as a separate module.
- **Day 27: Java interop and API validation.** `@JvmStatic`/`@JvmName`, Java interop test (`KMPLoggerJavaTest`), Kotlin binary-compatibility-validator `apiCheck`, consumer ProGuard/R8 rules.
- **Day 28: Sample apps.** Android sample (`CrashReportingTree`), a shared Compose or CLI sample that runs on iOS/Desktop.
- **Day 29: Docs.** README (usage guide, per-platform behaviour table, known limits), Dokka, CHANGELOG.
- **Day 30: Publishing.** Maven Central via vanniktech plugin, signing, release workflow, `0.1.0` tag.

## 4. Parity checklist (tick as each lands)

Cover every behaviour in section 1 with a test (~37 tests). Tests that depend on Android internals (UnknownHostException, API 26 truncation, 4000-char chunking) stay in `androidUnitTest` or `jvmTest`. All others go to `commonTest` so every target runs them.

## 5. Risks

- **DebugTree tag inference** on Native, JS and Wasm cannot match Android. This is a documented, per-platform limitation.
- **No KMP lint.** Lint rules only protect Android and JVM consumers.
- **Thread-local semantics** on Native with the new memory model. Cover with a concurrent test.
