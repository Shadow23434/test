package com.ai.note.domain.model.request

/*
 * Created by DucHH on 17/11/25
 */

data class RegisterRequest(
  val gmail: String,
  val password: String,
  val fullName: String,
  val phone: String? = null,
  val date: String? = null,
)
