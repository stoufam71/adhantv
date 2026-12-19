import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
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
    versionCode = 1
    versionName = "1.0"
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
      isMinifyEnabled = false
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

kotlin {
  jvmToolchain(17)
}

// The unlicensed Makkah adhan must never reach a Play release; tools/fetch-adhan.sh keeps it in src/debug.
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
  // a local, not a script property, so the configuration cache can store the check
  val strayMakkah = project.layout.projectDirectory.dir("src/main/res/raw").asFileTree.matching { include("adhan_makkah.*") }
  doFirst {
    check(strayMakkah.isEmpty) { "src/main/res/raw/adhan_makkah.* would ship in the release; run tools/fetch-adhan.sh to move it to the debug build" }
  }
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

  testImplementation(libs.junit)
  testImplementation(libs.org.json)
}
