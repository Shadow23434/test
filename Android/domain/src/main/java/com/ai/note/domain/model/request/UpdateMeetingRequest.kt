package com.ai.note.domain.model.request

/*
 * Created by DucHH on 17/11/25
 */

data class UpdateMeetingRequest(
  val meetingDate: String? = null,
  val filePath: String? = null,
  val description: String? = null,
  val title: String? = null,
)

