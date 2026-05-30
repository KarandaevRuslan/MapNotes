import java.util.Properties

plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("org.jetbrains.kotlin.plugin.compose")
  id("com.google.devtools.ksp")
}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()

if (keystorePropertiesFile.exists()) {
  keystorePropertiesFile.inputStream().use {
    keystoreProperties.load(it)
  }
}

fun keystoreProperty(name: String): String {
  return keystoreProperties[name] as String?
    ?: error("Missing '$name' in keystore.properties")
}

android {
  namespace = "com.mapnotes"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.mapnotes"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.1.0"

    vectorDrawables {
      useSupportLibrary = true
    }
  }

  signingConfigs {
    if (keystorePropertiesFile.exists()) {
      create("release") {
        storeFile = rootProject.file(keystoreProperty("storeFile"))
        storePassword = keystoreProperty("storePassword")
        keyAlias = keystoreProperty("keyAlias")
        keyPassword = keystoreProperty("keyPassword")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true

      if (keystorePropertiesFile.exists()) {
        signingConfig = signingConfigs.getByName("release")
      } else {
        error("keystore.properties is required for the signed release build")
      }

      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }

    create("unsignedRelease") {
      initWith(getByName("release"))

      signingConfig = null

      matchingFallbacks += listOf("release")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    // Required for AGP 8.x - without this, BuildConfig is not generated.
    buildConfig = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

dependencies {
  val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
  implementation(composeBom)

  implementation("androidx.core:core-ktx:1.13.1")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
  implementation("androidx.activity:activity-compose:1.9.0")

  // Compose
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-graphics")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material:material")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-extended")

  // Navigation
  implementation("androidx.navigation:navigation-compose:2.7.7")

  // Room local database
  val roomVersion = "2.7.2"
  implementation("androidx.room:room-runtime:$roomVersion")
  implementation("androidx.room:room-ktx:$roomVersion")
  ksp("androidx.room:room-compiler:$roomVersion")

  // ViewModel for Compose
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
  implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")

  // osmdroid - OpenStreetMap for Android without an API key.
  implementation("org.osmdroid:osmdroid-android:6.1.20")

  // Networking layer - Retrofit + Moshi with KSP codegen.
  implementation("com.squareup.retrofit2:retrofit:2.11.0")
  implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
  implementation("com.squareup.moshi:moshi:1.15.1")
  ksp("com.squareup.moshi:moshi-kotlin-codegen:1.15.1")
  implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

  // Coroutines.
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

  // Coil - loads weather icons from OpenWeatherMap.
  implementation("io.coil-kt:coil-compose:2.7.0")

  debugImplementation("androidx.compose.ui:ui-tooling")
  debugImplementation("androidx.compose.ui:ui-test-manifest")
}
