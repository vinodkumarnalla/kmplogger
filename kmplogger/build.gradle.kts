plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kmp.library)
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

  iosX64()
  iosArm64()
  iosSimulatorArm64()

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
