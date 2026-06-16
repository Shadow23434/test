package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.AuthService
import com.ai.note.data.remote.response.UserProfileDataResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */

interface UserRemoteDataSource {
  suspend fun getUserProfile(): Result<UserProfileDataResponse, ApiException>
}

internal class UserRemoteDataSourceImpl @Inject constructor(
  private val remoteErrorMapper: RemoteErrorMapper,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val authService: AuthService,
) : UserRemoteDataSource {

  override suspend fun getUserProfile(): Result<UserProfileDataResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        authService.getProfile()
      }
    }
}

