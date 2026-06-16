package com.ai.note.domain.model

/*
 * Created by DucHH on 23/11/25
 */

data class Employee(
  val id: String,
  val name: String,
  val dateOfBirth: String?,
  val platform: Int,
  val uidPlatform: String,
  val userId: String,
  val createdAt: String,
  val updatedAt: String,
)
