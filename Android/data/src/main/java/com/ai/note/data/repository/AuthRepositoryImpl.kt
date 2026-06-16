package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.remote.AuthRemoteDataSource
import com.ai.note.data.mapper.toLoginData
import com.ai.note.data.mapper.toLoginDomain
import com.ai.note.data.mapper.toRegisterData
import com.ai.note.data.mapper.toRegisterDomain
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Login
import com.ai.note.domain.model.Register
import com.ai.note.domain.model.User
import com.ai.note.domain.model.request.LoginRequest
import com.ai.note.domain.model.request.RegisterRequest
import com.ai.note.domain.repository.AuthRepository
import com.ai.note.domain.repository.LocalPreferencesRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import javax.inject.Inject
import kotlinx.coroutines.withContext

/*
 * Created by DucHH on 17/11/25
 */

class AuthRepositoryImpl @Inject constructor(
  private val localPreferencesRepository: LocalPreferencesRepository,
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val authRemoteDataSource: AuthRemoteDataSource,
) : AuthRepository {
  override suspend fun register(request: RegisterRequest): Result<Register, AppError> =
    withContext(appCoroutineDispatchers.io) {
      authRemoteDataSource.register(request.toRegisterData()).map { it.data.toRegisterDomain() }
    }

  override suspend fun login(request: LoginRequest): Result<Login, AppError> =
    withContext(appCoroutineDispatchers.io) {
      authRemoteDataSource.login(request.toLoginData()).map { response ->
        val loginData = response.data

        // Save tokens
        localPreferencesRepository.saveAccessToken(loginData.accessToken).join()
        localPreferencesRepository.saveRefreshToken(loginData.refreshToken).join()

        // Save user profile from login response
        val user = User(
          userId = loginData.userId,
          gmail = loginData.gmail,
          fullName = loginData.fullName,
          phone = null,
          date = null,
        )
        localPreferencesRepository.saveUserProfile(user).join()

        loginData.toLoginDomain()
      }
    }
}
