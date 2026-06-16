package com.ai.note.data.mapper

import com.ai.note.data.remote.request.LoginRequestDto
import com.ai.note.data.remote.request.RegisterRequestDto
import com.ai.note.data.remote.response.LoginResponse
import com.ai.note.data.remote.response.RegisterResponse
import com.ai.note.domain.model.Login
import com.ai.note.domain.model.Register
import com.ai.note.domain.model.request.LoginRequest
import com.ai.note.domain.model.request.RegisterRequest

/*
 * Created by DucHH on 17/11/25
 */

fun LoginResponse.toLoginDomain() = Login(
  userId = userId,
  gmail = gmail,
  fullName = fullName,
  accessToken = accessToken,
  refreshToken = refreshToken,
)

fun RegisterResponse.toRegisterDomain() = Register(
  userId = userId,
  gmail = gmail,
  fullName = fullName,
  phone = phone,
  date = date,
  createdAt = createdAt,
)

fun RegisterRequestDto.toRegisterDomain() = RegisterRequest(
  gmail = gmail,
  password = password,
  fullName = fullName,
  phone = phone,
  date = date,
)

fun LoginRequestDto.toLoginDomain() = LoginRequest(
  gmail = gmail,
  password = password,
)

fun RegisterRequest.toRegisterData() = RegisterRequestDto(
  gmail = gmail,
  password = password,
  fullName = fullName,
  phone = phone,
  date = date,
)

fun LoginRequest.toLoginData() = LoginRequestDto(
  gmail = gmail,
  password = password,
)
