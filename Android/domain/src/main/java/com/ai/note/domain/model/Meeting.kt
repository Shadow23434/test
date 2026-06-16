package com.ai.note.domain.model

/*
 * Created by DucHH on 17/11/25
 */

data class Meeting(
  val meetingId: String,
  val userId: String,
  val meetingDate: String?,
  val filePath: String?,
  val description: String?,
  val title: String?,
  val createdAt: String,
  val updatedAt: String,
)

