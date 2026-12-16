# Contributing

Thanks for helping. Bug reports, fixes, docs and ideas are all welcome.

## Before you start

- For anything bigger than a small fix, open an issue or a Discussion first so we can agree on the approach.
- Look for issues labelled `good first issue`.

## Setup

You need JDK 17+, the Android SDK (`local.properties` with `sdk.dir`), and Xcode for iOS tests.

```
gradle :kmplogger:testAndroidHostTest
gradle :kmplogger:iosSimulatorArm64Test    # needs Xcode
gradle :kmplogger:checkLegacyAbi           # fails when the public API changed
```

## Pull requests

- Keep each PR focused on one change.
- Add or update tests for behaviour changes.
- If the public API changes on purpose, run `gradle :kmplogger:updateLegacyAbi` and commit the `.api` files.
- Add a line under `## Unreleased` in `CHANGELOG.md`.
- Don't change `VERSION_NAME`. Maintainers do that when releasing.

## Reporting security issues

Please don't open a public issue. Use GitHub's "Report a vulnerability" button on the Security tab.

By contributing you agree that your work is licensed under Apache 2.0.
