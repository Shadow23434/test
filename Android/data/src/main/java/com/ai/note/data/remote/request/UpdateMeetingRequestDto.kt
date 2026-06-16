package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class UpdateMeetingRequestDto(
  @Json(name = "meeting_date") val meetingDate: String? = null,
  @Json(name = "file_path") val filePath: String? = null,
  @Json(name = "description") val description: String? = null,
  @Json(name = "title") val title: String? = null,
)

