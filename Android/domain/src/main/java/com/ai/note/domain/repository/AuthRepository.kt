package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Login
import com.ai.note.domain.model.Register
import com.ai.note.domain.model.request.LoginRequest
import com.ai.note.domain.model.request.RegisterRequest
import com.github.michaelbull.result.Result

/*
 * Created by DucHH on 17/11/25
 */
interface AuthRepository {
  suspend fun register(request: RegisterRequest): Result<Register, AppError>
  suspend fun login(request: LoginRequest): Result<Login, AppError>
}
