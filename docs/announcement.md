# Announcement drafts

Repo: https://github.com/vinodkumarnalla/kmplogger
Docs: https://vinodkumarnalla.github.io/kmplogger/

## Short post (X, Mastodon, LinkedIn, Kotlin Slack #multiplatform)

KMPLogger 0.1.2 is out: a Timber-style logger for Kotlin Multiplatform.

- Plant trees, log from shared code
- Lazy message lambdas, printf formatting that never throws
- Tag inferred from the calling class
- logcat on Android, os_log on iOS
- Works from Java and Swift (Maven Central + Swift Package Manager)

https://github.com/vinodkumarnalla/kmplogger

#KotlinMultiplatform #Kotlin #AndroidDev #iOSDev

## Reddit (r/Kotlin, r/androiddev)

Title: I built a Timber-style logger for Kotlin Multiplatform (Android + iOS)

Body: I wanted Timber's plant/Tree model in common code, with native output on each platform. KMPLogger logs to logcat on Android and os_log on iOS, infers the tag from the calling class, only builds the message when a tree will log it, and never throws on bad format strings. It is on Maven Central and Swift Package Manager. Feedback and issues welcome.

## Where to submit

- Kotlin Weekly: https://kotlinweekly.net (submit a link)
- Android Weekly: https://androidweekly.net/suggest
- awesome-kotlin: open a PR at https://github.com/KotlinBy/awesome-kotlin
- klibs.io: check that the library is listed, https://klibs.io
