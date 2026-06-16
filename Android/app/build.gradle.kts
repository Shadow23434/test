import com.ai.note.buildsrc.AppConfig
import com.ai.note.buildsrc.ModuleConfig
import com.ai.note.buildsrc.TestLibraries
import com.ai.note.buildsrc.loadAppConfig
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.jetbrains.kotlin.android)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.ksp)
  alias(libs.plugins.kotlin.parcelize)
  alias(libs.plugins.dagger.hilt.android)
  alias(libs.plugins.gms)
  alias(libs.plugins.firebase.crashlytics.plugin)
  alias(libs.plugins.firebase.perf)
}

apply(from = file("../auto_dimension.gradle"))

val appConfigProperties = loadAppConfig(rootProject.file("config.properties"))

android {
  namespace = "com.ai.note.taker.voice.recorder.master"
  compileSdk = AppConfig.compileSDK

  defaultConfig {
    applicationId = appConfigProperties.applicationId
    minSdk = AppConfig.minSDK
    targetSdk = AppConfig.targetSDK
    versionCode = AppConfig.versionCode
    versionName = AppConfig.versionName

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    ksp {
      arg("room.schemaLocation", "$projectDir/schemas")
    }
    setProperty("archivesBaseName", AppConfig.archivesBaseName)
  }

  signingConfigs {
    create("release") {
      val signingConfig = appConfigProperties.signingConfig

      storeFile = file(signingConfig.storeFile)
      storePassword = signingConfig.storePassword
      keyAlias = signingConfig.keyAlias
      keyPassword = signingConfig.keyPassword

      enableV1Signing = true
      enableV2Signing = true
    }
  }

  buildTypes {
    debug {
      isMinifyEnabled = false
      isShrinkResources = false
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
      )
    }
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      signingConfig = signingConfigs.getByName("release")
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
      )
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    isCoreLibraryDesugaringEnabled = true
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  testOptions {
    unitTests {
      isReturnDefaultValues = true
      isIncludeAndroidResources = true
    }
  }

  configurations {
    all {
      exclude(group = "com.google.firebase", module = "protolite-well-known-types")
    }
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(ModuleConfig.core))
  implementation(project(ModuleConfig.coreUi))
  implementation(project(ModuleConfig.data))
  implementation(project(ModuleConfig.domain))
  implementation(project(ModuleConfig.language))
  implementation(project(ModuleConfig.flowExt))

  coreLibraryDesugaring(libs.desugar.jdk.libs)

  // AndroidX profileinstaller
  implementation(libs.androidx.profileinstaller)

  // AndroidX Core
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.startup)
  implementation(libs.androidx.lifecycle.service)

  // Jetpack Compose
  implementation(platform(libs.compose.bom))
  implementation(libs.bundles.compose)
  debugImplementation(libs.compose.ui.tooling)
  debugImplementation(libs.compose.ui.test.manifest)

  // Dagger Hilt
  implementation(libs.dagger.hilt.android)
  ksp(libs.dagger.hilt.compiler)

  // Coroutines
  implementation(libs.bundles.kotlinx.coroutines)

  // Network
  implementation(libs.bundles.retrofit.okhttp3)
  implementation(libs.bundles.moshi)

  // Room Database
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  ksp(libs.androidx.room.compiler)

  // Utils
  implementation(libs.bundles.michael.kotlin.result)
  implementation(libs.timber)
  implementation(libs.multiDex)

  // Lottie
  implementation(libs.lottie)

  // Glide
  implementation(libs.glide)
  ksp(libs.glide.compiler)
  implementation(libs.glide.intergration)

  // Tests
  testImplementation(TestLibraries.junit)
  testImplementation(TestLibraries.mockk)
  testImplementation(TestLibraries.kotlinTestJUnit)
  testImplementation(TestLibraries.coroutinesTest)
  testImplementation(TestLibraries.turbine)
  testImplementation(TestLibraries.instantiator)
  testImplementation(TestLibraries.konsist)
  androidTestImplementation(TestLibraries.junitExt)
  androidTestImplementation(TestLibraries.espresso)

  implementation(libs.translate)
  implementation(libs.mlkit.text.recognition)
  implementation(libs.mlkit.text.recognition.devanagari)
  implementation(libs.mlkit.text.recognition.korean)
  implementation(libs.mlkit.text.recognition.japanese)
  implementation(libs.mlkit.text.recognition.chinese)

  // Firebase - Use BOM to manage versions
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.perf)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.analytics)
}
