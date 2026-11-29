plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "id.adzantv.core"
  compileSdk = 36
  defaultConfig {
    minSdk = 28
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation(libs.adhan)

  testImplementation(libs.junit)
  testImplementation(libs.org.json)
}
