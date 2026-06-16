package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 21/11/25
 */
@Keep
data class TaskListResponse(
  @Json(name = "status") val status: String,
  @Json(name = "tasks") val tasks: List<TaskResponse>,
)

