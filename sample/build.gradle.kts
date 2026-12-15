plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "sample"
  compileSdk = libs.versions.compileSdk.get().toInt()

  defaultConfig {
    applicationId = "io.github.vinodkumarnalla.kmplogger.sample"
    minSdk = libs.versions.minSdk.get().toInt()
    targetSdk = libs.versions.compileSdk.get().toInt()
    versionCode = 1
    versionName = "1.0"
  }
}

dependencies {
  implementation(project(":kmplogger"))
}
