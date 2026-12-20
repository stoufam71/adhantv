import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.google.services) // reads app/google-services.json (Firebase project adhantv-28a70)
  alias(libs.plugins.firebase.crashlytics)
}

// Play upload key: keystore.properties (git-ignored, see keystore.properties.example) or ADZANTV_* environment
// variables. With neither, release builds stay unsigned and debug builds are unaffected.
val keystore = Properties().apply { rootProject.file("keystore.properties").takeIf { it.isFile }?.reader()?.use(::load) }
fun signingValue(property: String, env: String): String? = keystore.getProperty(property) ?: System.getenv(env)
val uploadStoreFile = signingValue("storeFile", "ADZANTV_STORE_FILE")

android {
  namespace = "id.adzantv"
  compileSdk = 36
  defaultConfig {
    applicationId = "id.adzantv"
    minSdk = 28
    targetSdk = 36
    versionCode = 3
    versionName = "1.0.2" // semantic version; also names the APK and AAB below
  }
  signingConfigs {
    if (uploadStoreFile != null) {
      create("release") {
        storeFile = rootProject.file(uploadStoreFile)
        storePassword = signingValue("storePassword", "ADZANTV_STORE_PASSWORD")
        keyAlias = signingValue("keyAlias", "ADZANTV_KEY_ALIAS")
        keyPassword = signingValue("keyPassword", "ADZANTV_KEY_PASSWORD")
      }
    }
  }
  buildTypes {
    release {
      // R8 shrinks and obfuscates; Play reads the mapping from the AAB, the Crashlytics plugin uploads it to Firebase
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
      signingConfig = signingConfigs.findByName("release")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
  }
}

// adzantv-1.0.0-debug.apk, adzantv-1.0.0-release.aab
base.archivesName = "adzantv-${android.defaultConfig.versionName}"

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.savedstate.ktx)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.foundation)
  implementation(libs.androidx.compose.material3)
  implementation(libs.adhan)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.analytics)
  implementation(libs.firebase.crashlytics)
  // Firebase Analytics pulls fragment 1.1.0 through play-services-basement, which Play flags as outdated
  implementation(libs.androidx.fragment)

  testImplementation(libs.junit)
  testImplementation(libs.org.json)
}
