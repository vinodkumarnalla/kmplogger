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
      url: "https://github.com/vinodkumarnalla/kmplogger/releases/download/v0.1.2/KMPLoggerKit.xcframework.zip",
      checksum: "2c662be7462a52893fd746ed32a42f55bb51b619e39cccd231d71ee5e92c731d"
    ),
  ]
)
