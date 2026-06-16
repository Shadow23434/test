import com.ai.note.buildsrc.AppConfig
import com.ai.note.buildsrc.ModuleConfig
import com.google.protobuf.gradle.id
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.jetbrains.kotlin.android)
  alias(libs.plugins.dagger.hilt.android)
  alias(libs.plugins.ksp)
  alias(libs.plugins.kotlin.parcelize)
  alias(libs.plugins.google.protobuf)
}

android {
  namespace = "com.ai.note.data"
  compileSdk = AppConfig.compileSDK

  defaultConfig {
    minSdk = AppConfig.minSDK

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {

    debug {
      buildConfigField("String", "API_DOMAIN", "\"https://datn.tedux.vn/\"")
      buildConfigField("String", "API_KEY", "\"chuawco\"")
    }

    release {
      isMinifyEnabled = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
      )
      buildConfigField("String", "API_DOMAIN", "\"http://10.0.2.2:3000/\"")
      buildConfigField("String", "API_KEY", "\"chuawco\"")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    buildConfig = true
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(ModuleConfig.core))
  implementation(project(ModuleConfig.flowExt))
  implementation(project(ModuleConfig.domain))

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.annotation.jvm)

  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)

  implementation(libs.dagger.hilt.android)
  ksp(libs.dagger.hilt.compiler)

  // Room Database
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  ksp(libs.androidx.room.compiler)

  // Network
  implementation(libs.bundles.retrofit.okhttp3)
  implementation(libs.bundles.moshi)

  // Coroutines
  implementation(libs.bundles.kotlinx.coroutines)

  // Functional,Monads,Coroutines,Result
  implementation(libs.bundles.michael.kotlin.result)

  // DataStore and Proto DataStore
  implementation(libs.androidx.datastore)
  implementation(libs.javaLite)
  implementation(libs.kotlinLite)

  // DateTime-API
  implementation(libs.kotlinx.datetime)
}

protobuf {
  protoc {
    artifact =
      libs.google.protobuf.protoc.get().toString()
  }

  // Generates the java Protobuf-lite code for the Protobufs in this project. See
  // https://github.com/google/protobuf-gradle-plugin#customizing-protobuf-compilation
  // for more information.
  generateProtoTasks {
    all().forEach { task ->
      task.builtins {
        id("java") { option("lite") }
        id("kotlin") { option("lite") }
      }
    }
  }
}

androidComponents {
  onVariants(selector().all()) { variant ->
    afterEvaluate {
      val capName = variant.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
      tasks.named("ksp${capName}Kotlin") {
        dependsOn(tasks.named("generate${capName}Proto"))
      }
    }
  }
}
