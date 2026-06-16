# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
-keep class com.google.firebase.perf.** { *; }
-keep class com.google.firebase.perf.network.FirebasePerfUrlConnection { *; }
-keep class com.google.firebase.perf.** { *; }
-keep class com.google.firebase.perf.network.** { *; }

# Keep domain layer - repositories and use cases
-keep interface com.ai.note.domain.repository.** { *; }
-keep class com.ai.note.domain.repository.** { *; }
-keep class com.ai.note.domain.usecase.** { *; }
-keep class com.ai.note.domain.model.** { *; }

# Keep data layer implementation
-keep class com.ai.note.data.repository.** { *; }

