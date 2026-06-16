package com.ai.note.data.remote.di

import android.content.Context
import com.ai.note.core.getDeviceId
import com.ai.note.data.BuildConfig
import com.ai.note.data.remote.AuthService
import com.ai.note.data.remote.EmployeeService
import com.ai.note.data.remote.MeetingService
import com.ai.note.data.remote.TaskService
import com.ai.note.data.remote.intercepter.AuthInterceptor
import com.ai.note.data.remote.response.ErrorResponse
import com.ai.note.data.remote.response.RefreshTokenService
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Duration
import javax.inject.Qualifier
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

// region Movie API
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AINoteApiRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AINoteApiOkHttpClient
// endregion

// region Public API
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PublicTokenApiRetrofit

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class PublicApiOkHttpClient
// endregion

@Qualifier
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
annotation class DeviceId

@Qualifier
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
annotation class AINoteApiBaseUrl

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApiKeyPetsQualifier

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkModule {

  companion object {
    @Suppress("MagicNumber")
    private object OkHttpClientConfig {
      val OK_HTTP_CLIENT_READ_TIMEOUT = Duration.ofSeconds(30)!!
      val OK_HTTP_CLIENT_WRITE_TIMEOUT = Duration.ofSeconds(30)!!
      val OK_HTTP_CLIENT_CONNECT_TIMEOUT = Duration.ofSeconds(30)!!
    }

    @OptIn(ExperimentalStdlibApi::class)
    @Provides
    fun errorResponseJsonAdapter(moshi: Moshi): JsonAdapter<ErrorResponse> = moshi.adapter()

    @Provides
    @AINoteApiBaseUrl
    fun movieApiBaseUrl(): String = BuildConfig.API_DOMAIN

    @Provides
    @DeviceId
    fun providesDeviceId(@ApplicationContext context: Context): String = getDeviceId(context)

    // region Movie API
    @Provides
    @Singleton
    @AINoteApiRetrofit
    fun providesMovieRetrofit(
      @AINoteApiBaseUrl baseUrl: String,
      moshi: Moshi,
      @AINoteApiOkHttpClient okHttpClient: OkHttpClient,
    ): Retrofit = Retrofit
      .Builder()
      .baseUrl(baseUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()

    @Provides
    @AINoteApiOkHttpClient
    fun provideOkHttpClient(
      httpLoggingInterceptor: HttpLoggingInterceptor,
      authInterceptor: AuthInterceptor,
    ): OkHttpClient = OkHttpClient.Builder().readTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_READ_TIMEOUT)
      .writeTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_WRITE_TIMEOUT)
      .connectTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_CONNECT_TIMEOUT)
      .addInterceptor(httpLoggingInterceptor)
      .addInterceptor(authInterceptor)
      .build()

    @Provides
    @Singleton
    fun providesAuthService(@PublicTokenApiRetrofit retrofit: Retrofit): AuthService = AuthService(retrofit)

    @Provides
    @Singleton
    fun providesEmployeeService(@AINoteApiRetrofit retrofit: Retrofit): EmployeeService = EmployeeService(retrofit)

    @Provides
    @Singleton
    fun providesMovieService(@AINoteApiRetrofit retrofit: Retrofit): MeetingService = MeetingService(retrofit)

    @Provides
    @Singleton
    fun providesTaskService(@AINoteApiRetrofit retrofit: Retrofit): TaskService = TaskService(retrofit)

    // endregion

    // Region Public API
    @Provides
    @Singleton
    @PublicTokenApiRetrofit
    fun providesPublicTokenRetrofit(
      @AINoteApiBaseUrl baseUrl: String,
      moshi: Moshi,
      @PublicApiOkHttpClient okHttpClient: OkHttpClient,
    ): Retrofit = Retrofit.Builder().baseUrl(
      baseUrl,
    ).client(okHttpClient).addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()

    @Provides
    @PublicApiOkHttpClient
    fun providePublicOkHttpClient(httpLoggingInterceptor: HttpLoggingInterceptor): OkHttpClient = OkHttpClient.Builder()
      .readTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_READ_TIMEOUT)
      .writeTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_WRITE_TIMEOUT)
      .connectTimeout(OkHttpClientConfig.OK_HTTP_CLIENT_CONNECT_TIMEOUT)
      .addInterceptor(httpLoggingInterceptor)
      .build()

    @Provides
    @Singleton
    fun providesRefreshTokenService(@PublicTokenApiRetrofit retrofit: Retrofit): RefreshTokenService =
      RefreshTokenService(retrofit)
    // endregion

    @Provides
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
      val interceptor = HttpLoggingInterceptor()

      interceptor.level =
        if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.HEADERS else HttpLoggingInterceptor.Level.NONE

      return interceptor
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi
      .Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }
}
