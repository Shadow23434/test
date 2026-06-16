package com.ai.note.domain.model

/*
 * Created by DucHH on 17/11/25
 */

data class Register(
  val userId: String,
  val gmail: String,
  val fullName: String,
  val phone: String?,
  val date: String?,
  val createdAt: String,
)
