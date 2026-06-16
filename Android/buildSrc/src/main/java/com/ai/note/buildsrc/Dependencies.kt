package com.ai.note.buildsrc

import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

object BuildPlugins {
  object BuildType {
    const val release = "release"
    const val debug = "debug"
  }

  object Flavor {
    object Dimension {
      const val version = "version"
    }

    const val demo = "demo"
    const val full = "full"
  }
}

object Keys {
  const val apiKey = ""
  const val apiDomain = ""
}

object ModuleConfig {
  const val core = ":core"
  const val coreUi = ":core-ui"
  const val domain = ":domain"
  const val data = ":data"
  const val flowExt = ":flowExt"
  const val buildSrc = ":buildSrc"
  const val language = ":language"
}

object Versions {
  const val glide = "4.16.0"
}

object AppConfig {
  const val minSDK = 26
  const val targetSDK = 36
  const val compileSDK = 36

  // Define version name with major, minor, patch
  private const val versionMajor = 1
  private const val versionMinor = 0 // 0-99
  private const val versionPatch = 0 // 0-9
  private const val versionCodeVal = 1 // 1-99, Need to reset when version name changes

  const val versionCode =
    (versionMajor * 10_000) + (versionMinor * 1_000) + (versionPatch * 100) + versionCodeVal
  const val versionName = "$versionMajor.$versionMinor.$versionPatch"

  const val testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

  val archivesBaseName =
    "AppName" + "_v${versionName}_($versionCode)_${getFormattedDate()}"
}

fun loadAppConfig(fileConfig: File): AppConfigProperties {
  val configProperties = loadConfigProperties(fileConfig)
  val buildFlavor = configProperties["buildFlavor"].toString()
  val applicationId = configProperties["applicationId"].toString()
  val signingConfig = SigningConfigProperties(
    storeFile = configProperties["storeFile"] as String,
    storePassword = configProperties["storePassword"] as String,
    keyAlias = configProperties["keyAlias"] as String,
    keyPassword = configProperties["keyPassword"] as String,
  )
  return AppConfigProperties(signingConfig, applicationId, buildFlavor)
}

object Glide {
  const val glide = "com.github.bumptech.glide:glide:${Versions.glide}"
  const val compiler = "com.github.bumptech.glide:compiler:${Versions.glide}"
  const val integration = "com.github.bumptech.glide:okhttp3-integration:${Versions.glide}"
}

object TestLibraries {
  object Versions {
    const val junit = "4.13.2"
    const val junitExt = "1.1.3"
    const val espresso = "3.4.0"
    const val kotlinKover = "0.6.1"
    const val mockk = "1.13.2"
    const val turbine = "0.11.0"
    const val instantiator = "1.0.0"
    const val glide = "4.16.0"
  }

  const val junit = "junit:junit:${Versions.junit}"
  const val junitExt = "androidx.test.ext:junit:${Versions.junitExt}"
  const val espresso = "androidx.test.espresso:espresso-core:${Versions.espresso}"
  const val mockk = "io.mockk:mockk:${Versions.mockk}"
  const val kotlinTestJUnit = "org.jetbrains.kotlin:kotlin-test-junit:1.9.10"
  const val coroutinesTest = "org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3"
  const val turbine = "app.cash.turbine:turbine:${Versions.turbine}"
  const val instantiator = "com.hannesdorfmann.instantiator:instantiator:${Versions.instantiator}"
  const val konsist = "com.lemonappdev:konsist:0.16.1"
}

data class SigningConfigProperties(
  val storeFile: String,
  val storePassword: String,
  val keyAlias: String,
  val keyPassword: String,
)

data class AppConfigProperties(
  val signingConfig: SigningConfigProperties,
  val applicationId: String,
  val buildFlavor: String,
) {

  fun isDebug(): Boolean = buildFlavor == BuildPlugins.BuildType.debug
}

fun loadConfigProperties(file: File): Properties {
  val properties = Properties()
  runCatching {
    properties.load(FileInputStream(file))
  }
  return properties
}

fun getFormattedDate(): String {
  val sdf = SimpleDateFormat("dd_MM_yyyy-HH_mm", Locale.getDefault())
  return sdf.format(Date())
}
