import com.ai.note.buildsrc.AppConfig
import com.ai.note.buildsrc.TestLibraries
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.jetbrains.kotlin.android)
  alias(libs.plugins.ksp)
  alias(libs.plugins.kotlin.parcelize)
}

android {
  namespace = "com.ai.note.domain"
  compileSdk = AppConfig.compileSDK

  defaultConfig {
    minSdk = 24

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
      )
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(libs.androidx.annotation.jvm)

  // Dependency Injection
  implementation(libs.javax.inject)

  // Tests
  testImplementation(TestLibraries.junit)
  testImplementation(TestLibraries.mockk)
  testImplementation(TestLibraries.kotlinTestJUnit)
  testImplementation(TestLibraries.coroutinesTest)

  // Coroutines
  implementation(libs.bundles.kotlinx.coroutines)

  // Functional, Monads, Coroutines, Result
  implementation(libs.bundles.michael.kotlin.result)
  implementation(libs.bundles.moshi)
}
