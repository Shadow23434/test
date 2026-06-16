package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.AuthService
import com.ai.note.data.remote.request.LoginRequestDto
import com.ai.note.data.remote.request.RegisterRequestDto
import com.ai.note.data.remote.response.BaseResponse
import com.ai.note.data.remote.response.LoginResponse
import com.ai.note.data.remote.response.RegisterResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 17/11/25
 */

interface AuthRemoteDataSource {
  suspend fun register(request: RegisterRequestDto): Result<BaseResponse<RegisterResponse>, ApiException>
  suspend fun login(request: LoginRequestDto): Result<BaseResponse<LoginResponse>, ApiException>
}

internal class AuthRemoteDataSourceImpl @Inject constructor(
  private val remoteErrorMapper: RemoteErrorMapper,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val authService: AuthService,
) : AuthRemoteDataSource {
  override suspend fun register(request: RegisterRequestDto): Result<BaseResponse<RegisterResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        authService.register(request)
      }
    }

  override suspend fun login(request: LoginRequestDto): Result<BaseResponse<LoginResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        authService.login(request)
      }
    }

}
