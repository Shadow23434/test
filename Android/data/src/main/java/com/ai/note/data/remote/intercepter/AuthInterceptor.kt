package com.ai.note.data.remote.intercepter

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.request.RefreshTokenRequestDto
import com.ai.note.data.remote.response.RefreshTokenService
import com.ai.note.domain.repository.LocalPreferencesRepository
import com.github.michaelbull.result.fold
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor @Inject constructor(
  private val localPreferencesRepository: LocalPreferencesRepository,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val refreshTokenService: RefreshTokenService,
  private val remoteErrorMapper: RemoteErrorMapper,
) : Interceptor {

  companion object {
    const val HEADER_AUTHORIZATION = "Authorization"
    const val TOKEN_TYPE = "Bearer"
    const val UN_AUTH_CODE = 401
    const val FORBIDDEN_CODE = 403
  }

  private val mutex = Mutex()

  override fun intercept(chain: Interceptor.Chain): Response {
    val originalRequest = chain.request()

    var accessToken = runBlocking {
      localPreferencesRepository.accessToken.first()
    }

    val requestWithToken = originalRequest.newBuilder()
      .addHeader(HEADER_AUTHORIZATION, "$TOKEN_TYPE $accessToken")
      .build()

    var response = chain.proceed(requestWithToken)

    if (response.code == UN_AUTH_CODE || response.code == FORBIDDEN_CODE) {
      response.close()

      val newToken: String? = runBlocking(coroutineDispatchers.io) {
        mutex.withLock {
          val maybeUpdatedToken = localPreferencesRepository.accessToken.first()
          when {
            maybeUpdatedToken.isEmpty() -> {
              null
            }

            maybeUpdatedToken != accessToken -> {
              maybeUpdatedToken
            }

            else -> {
              refreshAccessToken()
            }
          }
        }
      }

      if (newToken != null) {
        accessToken = newToken
        val newRequestWithToken = originalRequest.newBuilder()
          .addHeader(HEADER_AUTHORIZATION, "$TOKEN_TYPE $accessToken")
          .build()
        response = chain.proceed(newRequestWithToken)
      } else {
        runBlocking(coroutineDispatchers.io) {
          localPreferencesRepository.saveAccessToken("").join()
          localPreferencesRepository.saveRefreshToken("").join()
        }
      }
    }

    return response
  }

  private fun refreshAccessToken(): String? = runBlocking(coroutineDispatchers.io) {
    val refreshToken = localPreferencesRepository.refreshToken.first()

    catchingApiException(remoteErrorMapper) {
      refreshTokenService.refreshToken(RefreshTokenRequestDto(refreshToken))
    }.fold(
      success = {
        it.data.let { token ->
          localPreferencesRepository.saveAccessToken(token.accessToken).join()
          localPreferencesRepository.saveRefreshToken(token.refreshToken).join()
          token.accessToken
        }
      },
      failure = {
        null
      },
    )
  }
}
