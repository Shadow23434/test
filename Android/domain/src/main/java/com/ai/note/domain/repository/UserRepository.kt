package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.User
import com.github.michaelbull.result.Result

/*
 * Created by DucHH on 21/11/25
 */

interface UserRepository {
  suspend fun getUserProfile(): Result<User, AppError>
}

