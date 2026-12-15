// swift-tools-version:5.9
// Swift Package Manager entry point for iOS apps that do not use Gradle.
// The release workflow (.github/workflows/release.yml) rewrites `url` and `checksum` on each
// release tag, so always depend on a version tag, not on a branch.
import PackageDescription

let package = Package(
  name: "KMPLogger",
  platforms: [.iOS(.v15)],
  products: [
    .library(name: "KMPLoggerKit", targets: ["KMPLoggerKit"]),
  ],
  targets: [
    .binaryTarget(
      name: "KMPLoggerKit",
      url: "https://github.com/vinodkumarnalla/kmplogger/releases/download/v0.0.0/KMPLoggerKit.xcframework.zip",
      checksum: "0000000000000000000000000000000000000000000000000000000000000000"
    ),
  ]
)
