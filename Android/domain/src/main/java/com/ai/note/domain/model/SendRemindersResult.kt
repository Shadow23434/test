package com.ai.note.domain.model

/*
 * Created by DucHH on 23/11/25
 */

data class SendRemindersResult(
  val results: List<ReminderResult>,
)

data class ReminderResult(
  val taskId: String,
  val status: String,
  val platform: String?,
  val reason: String?,
  val error: String?,
)

