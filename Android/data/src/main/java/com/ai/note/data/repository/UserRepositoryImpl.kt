package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.remote.UserRemoteDataSource
import com.ai.note.data.mapper.toUserDomain
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.User
import com.ai.note.domain.repository.UserRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */

internal class UserRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val userRemoteDataSource: UserRemoteDataSource,
) : UserRepository {

  override suspend fun getUserProfile(): Result<User, AppError> =
    withContext(appCoroutineDispatchers.io) {
      userRemoteDataSource.getUserProfile().map { it.data.toUserDomain() }
    }
}

