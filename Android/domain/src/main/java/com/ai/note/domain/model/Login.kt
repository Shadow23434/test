package com.ai.note.domain.model

/*
 * Created by DucHH on 17/11/25
 */

data class Login(
  val userId: String,
  val gmail: String,
  val fullName: String,
  val accessToken: String,
  val refreshToken: String,
)
