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
-dontwarn java.lang.invoke.StringConcatFactory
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


#### Nav
-keepnames class androidx.navigation.fragment.NavHostFragment
-keepnames class * extends android.os.Parcelable
-keepnames class * extends java.io.Serializable

#### OkHttp, Retrofit and Moshi
-dontwarn okhttp3.**
-dontwarn retrofit2.Platform$Java8
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonQualifier interface *
-dontwarn org.jetbrains.annotations.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}

#### Data Store

-keep class androidx.datastore.*.** {*;}
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite* {
   <fields>;
}


-keepattributes Signature

-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-keepclassmembers @com.squareup.moshi.JsonClass @kotlin.Metadata class * {
    synthetic <init>(...);
}


-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
}

-keep @com.squareup.moshi.JsonQualifier @interface *

# Enum field names are used by the integrated EnumJsonAdapter.
# values() is synthesized by the Kotlin compiler and is used by EnumJsonAdapter indirectly
# Annotate enums with @JsonClass(generateAdapter = false) to use them with Moshi.
-keepclassmembers @com.squareup.moshi.JsonClass class * extends java.lang.Enum {
    <fields>;
    **[] values();
}

# Keep helper method to avoid R8 optimisation that would keep all Kotlin Metadata when unwanted
-keepclassmembers class com.squareup.moshi.internal.Util {
    private static java.lang.String getKotlinMetadataClassName();
}

-keep class com.google.protobuf.** { *; }
-keep class **.proto.** { *; }
-dontwarn com.google.protobuf.**

-keep class com.ai.note.core.** { *; }
-dontwarn com.ai.note.core.**

-keep class com.ai.note.data.** { *; }
-keepclassmembers class com.ai.note.data.** { *; }
-dontwarn com.ai.note.data.**

-keep class com.ai.note.domain.** { *; }
-keep class com.ai.note.domain.model.** { *; }
-keep class com.ai.note.domain.repository.** { *; }
-keep class com.ai.note.domain.usecase.** { *; }

-dontwarn com.ai.note.domain.repository.**
-dontwarn com.ai.note.domain.model.**
-dontwarn com.ai.note.domain.usecase.**

-keep class com.ai.note.core.** { *; }

-keep class com.ai.note.ui.internal.** { *; }
-dontwarn com.ai.note.ui.internal.**
-dontwarn com.ai.note.ui.**

-keep class com.ai.note.data.utils.ConnectivityManagerNetworkMonitor
-keep class com.ai.note.data.utils.NetworkMonitor
-dontwarn com.ai.note.data.utils.ConnectivityManagerNetworkMonitor
-keep class com.ai.note.data.utils.NetworkMonitor

-dontwarn java.lang.invoke.StringConcatFactory

-keep class androidx.datastore.*.** {*;}
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite* {
   <fields>;
}

-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** {
  *;
}

-keep class com.ai.note.data.repository.*.** {  *;}
-keepclassmembers class com.ai.note.data.repository.*.** {  *;}

-dontwarn com.ai.note.core.dispatcher.AppCoroutineDispatchers
-dontwarn com.ai.note.core.dispatcher.AppCoroutineScope
-dontwarn com.ai.note.core.dispatcher.DefaultAppCoroutineDispatchers
-dontwarn com.ai.note.core.dispatcher.DefaultAppCoroutineScope
-dontwarn com.ai.note.data.database.dao.FavoriteCatDao
-dontwarn com.ai.note.data.database.di.DatabaseModule_Companion_ProvideFavoriteCatDaoFactory
-dontwarn com.ai.note.data.database.di.DatabaseModule_Companion_ProvidePetsAppDatabaseFactory
-dontwarn com.ai.note.data.datasource.datastore.DataStoreModule_LocalPreferenceDataStoreFactory
-dontwarn com.ai.note.data.datasource.datastore.DataStoreModule_LocalPreferencesSerializerFactory
-dontwarn com.ai.note.data.datasource.local.FavoriteLocalDataSource
-dontwarn com.ai.note.data.datasource.local.FavoriteLocalDataSourceImpl
-dontwarn com.ai.note.data.datasource.remote.MovieRemoteDataSource
-dontwarn com.ai.note.data.repository.MovieRemoteDataSourceImpl
-dontwarn com.ai.note.data.repository.HomeRepositoryImpl
-dontwarn com.ai.note.data.mapper.either.LocalErrorMapper
-dontwarn com.ai.note.data.mapper.either.LocalErrorMapperImpl
-dontwarn com.ai.note.data.mapper.either.RemoteErrorMapper
-dontwarn com.ai.note.data.mapper.either.RemoteErrorMapperImpl
-dontwarn com.ai.note.data.remote.MovieService
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ErrorResponseJsonAdapterFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_PetApiBaseUrlFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvideApiKeyClientFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvideHttpLoggingInterceptorFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvideMoshiFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvideOkHttpClientFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvidesMovieRetrofitFactory
-dontwarn com.ai.note.data.remote.di.NetworkModule_Companion_ProvidesMovieServiceFactory
-dontwarn com.ai.note.data.remote.intercepter.AuthInterceptor
-dontwarn com.ai.note.data.repository.FavoriteRepositoryImpl
-dontwarn com.ai.note.data.repository.LocalPreferencesRepositoryImpl
-dontwarn com.ai.note.data.repository.MovieRepositoryImpl
-dontwarn com.ai.note.data.repository.UserRepositoryImpl
-dontwarn com.ai.note.data.utils.ConnectivityManagerNetworkMonitor
-dontwarn com.ai.note.data.utils.NetworkMonitor

-dontwarn com.ai.note.data.remote.response.CatResponse
-dontwarn com.ai.note.data.remote.response.ErrorResponse
