# KMPLogger project rules

## What this is
KMPLogger is a Kotlin Multiplatform logging library. Package and module: `kmplogger`. Maven group: `io.github.vinodkumarnalla`. Targets: Android and iOS (`iosArm64`, `iosSimulatorArm64`, `iosX64`). Keep the build structured so more targets can be added later.

## Daily workflow
- The roadmap is `kmplogger-plan.md`. Work is done one day (one feature) at a time.
- Find the next day from the last entry in `CHANGELOG.md`. Do only that day unless the user asks for more.
- Each day: implement, add tests in `commonTest` (platform-only behaviour goes in `androidHostTest` or `iosTest`), run tests, add one line to `CHANGELOG.md`, commit as `Day N: <summary>` on a branch `day-N-<slug>`, push the branch, and open a PR into `main` with `gh pr create`. Never push directly to `main`.
- Reuse `TestTree` in `commonTest` for assertions on logged output.

## Naming and wording
- Never mention any other logging library, its name, its author or its repository anywhere: code, comments, docs, commit messages, the GitHub repo description.
- Use the project's own names: `KMPLogger`, `KMPLogger.Tree`, `KMPLogger.Loggers`, `KMPLogger.DebugTree`, `Priority`.

## Environment
- Git hosting is GitHub, account `vinodkumarnalla`, repo `vinodkumarnalla/kmplogger` (private). Use `gh`, not `glab`.
- On this machine, `./gradlew` cannot download its distribution. Use the Homebrew `gradle` (same version, 9.9.3).
- Xcode is installed at `/Applications/Xcode.app`, but `xcode-select` points at the Command Line Tools. Prefix iOS Gradle tasks with `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer` (not needed if the user has run `sudo xcode-select -s` on it). The project has no CI.
- Local test commands, both run every day:
  - Android: `gradle :kmplogger:testAndroidHostTest`
  - iOS: `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer gradle :kmplogger:iosSimulatorArm64Test`

## Code conventions
- `explicitApi()` is on: every public declaration needs an explicit visibility and return type.
- Put logic in `commonMain`. Use small `internal expect` functions only where a platform API is required.
- Two-space indentation, trailing commas.
