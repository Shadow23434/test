package com.ai.note.domain.usecase

import android.util.Log
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.User
import com.ai.note.domain.repository.LocalPreferencesRepository
import com.ai.note.domain.repository.UserRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.onSuccess
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */

class GetUserProfileUseCase @Inject constructor(
  private val userRepository: UserRepository,
  private val localPreferencesRepository: LocalPreferencesRepository,
) {
  suspend operator fun invoke(): Result<User, AppError> {
    return userRepository.getUserProfile().onSuccess { user ->
      Log.d("GetUserProfileUseCase", "Fetched user profile: $user")
      localPreferencesRepository.saveUserProfile(user)
    }
  }
}

