# Releasing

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
