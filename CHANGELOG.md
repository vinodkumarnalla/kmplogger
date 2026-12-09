# Changelog

## Unreleased

- Day 1: Project skeleton for Android and iOS.
- Day 2: `Priority` constants and abstract `KMPLogger.Tree` with `log(priority, tag, message, t)`.
- Day 3: Level functions `verbose/debug/info/warn/error/assert` taking an optional `tag` and a lazy `message` lambda.
- Day 4: Throwable support. Level functions take an optional `throwable`, and `message` is optional. The stack trace is appended to the message, or logged alone.
- Day 5: Public `log(priority, tag, throwable, message)` for a runtime priority. Level functions delegate to it.
- Day 6: Overridable `isLoggable(tag, priority)`. The message lambda is not evaluated when it returns false.
- Days 7 to 10: Skipped by design. Tags are a per-call parameter, and string templates replace printf-style formatting.
