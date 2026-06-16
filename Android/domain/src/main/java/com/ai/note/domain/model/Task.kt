package com.ai.note.domain.model

/*
 * Created by DucHH on 21/11/25
 */

data class Task(
  val taskId: String,
  val taskIdPlatform: String = "Google",
  val description: String,
  val priority: String,
  val assignee: String,
  val reporter: String?,
  val createdAt: String,
  val updatedAt: String
)
