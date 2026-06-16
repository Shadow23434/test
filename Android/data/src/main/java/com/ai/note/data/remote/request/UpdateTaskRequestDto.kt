package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 23/11/25
 */
@Keep
data class UpdateTaskRequestDto(
  @Json(name = "userId") val userId: String,
  @Json(name = "taskId") val taskId: String,
  @Json(name = "description") val description: String? = null,
  @Json(name = "priority") val priority: String? = null,
  @Json(name = "assignee") val assignee: String? = null,
)

