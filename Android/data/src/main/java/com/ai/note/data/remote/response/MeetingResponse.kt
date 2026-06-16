package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class MeetingResponse(
  @Json(name = "meeting_id") val meetingId: String,
  @Json(name = "user_id") val userId: String,
  @Json(name = "meeting_date") val meetingDate: String? = null,
  @Json(name = "file_path") val filePath: String? = null,
  @Json(name = "description") val description: String? = null,
  @Json(name = "title") val title: String? = null,
  @Json(name = "created_at") val createdAt: String,
  @Json(name = "updated_at") val updatedAt: String,
)

