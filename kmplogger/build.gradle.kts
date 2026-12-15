import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kmp.library)
  alias(libs.plugins.maven.publish)
  alias(libs.plugins.dokka)
}

kotlin {
  explicitApi()

  // Public API dump in `kmplogger/api`. `gradle :kmplogger:checkLegacyAbi` fails on changes.
  @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
  abiValidation {
  }
  compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }

  androidLibrary {
    namespace = "kmplogger"
    compileSdk = libs.versions.compileSdk.get().toInt()
    minSdk = libs.versions.minSdk.get().toInt()

    withJava()

    withHostTest {}
  }

  // XCFramework for Swift Package Manager:
  // `gradle :kmplogger:assembleKMPLoggerKitReleaseXCFramework`.
  val xcFramework = XCFramework("KMPLoggerKit")
  listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "KMPLoggerKit"
      isStatic = true
      xcFramework.add(this)
    }
  }

  targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
    if (konanTarget.family.isAppleFamily) {
      compilations.getByName("main").cinterops.create("kmploggeroslog") {
        defFile(project.file("src/nativeInterop/cinterop/kmploggeroslog.def"))
      }
    }
  }

  sourceSets {
    commonTest.dependencies { implementation(libs.kotlin.test) }
  }
}

// Publishing to Maven Central. Credentials and the signing key are read from
// ~/.gradle/gradle.properties (or ORG_GRADLE_PROJECT_* environment variables), never from this repo:
// mavenCentralUsername, mavenCentralPassword, signingInMemoryKey, signingInMemoryKeyPassword.
mavenPublishing {
  publishToMavenCentral()
  // Only sign when a key is configured, so publishToMavenLocal works without one.
  if (providers.gradleProperty("signingInMemoryKey").isPresent) {
    signAllPublications()
  }

  // Group and version come from GROUP and VERSION_NAME in gradle.properties. The artifact ID is
  // the module name, `kmplogger`.

  pom {
    name.set("KMPLogger")
    description.set("Small, extensible Kotlin Multiplatform logger for Android and iOS.")
    inceptionYear.set("2026")
    url.set("https://github.com/vinodkumarnalla/kmplogger")
    licenses {
      license {
        name.set("The Apache License, Version 2.0")
        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
        distribution.set("repo")
      }
    }
    developers {
      developer {
        id.set("vinodkumarnalla")
        name.set("Vinod Kumar Nalla")
        url.set("https://github.com/vinodkumarnalla")
      }
    }
    scm {
      url.set("https://github.com/vinodkumarnalla/kmplogger")
      connection.set("scm:git:https://github.com/vinodkumarnalla/kmplogger.git")
      developerConnection.set("scm:git:ssh://git@github.com/vinodkumarnalla/kmplogger.git")
    }
  }
}

// API reference: `gradle :kmplogger:dokkaGeneratePublicationHtml` writes kmplogger/build/dokka/html.
dokka {
  moduleName.set("KMPLogger")
  dokkaSourceSets.configureEach {
    sourceLink {
      localDirectory.set(projectDir.resolve("src"))
      remoteUrl("https://github.com/vinodkumarnalla/kmplogger/tree/main/kmplogger/src")
      remoteLineSuffix.set("#L")
    }
  }
}
