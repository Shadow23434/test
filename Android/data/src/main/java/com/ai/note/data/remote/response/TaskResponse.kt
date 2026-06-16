package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 21/11/25
 */
@Keep
data class TaskResponse(
  @Json(name = "task_id") val taskId: String,
  @Json(name = "task_id_platfrom") val taskIdPlatform: String?,
  @Json(name = "description") val description: String,
  @Json(name = "priority") val priority: String,
  @Json(name = "assignee") val assignee: String,
  @Json(name = "reporter") val reporter: String?,
  @Json(name = "created_at") val createdAt: String,
  @Json(name = "updated_at") val updatedAt: String,
)
