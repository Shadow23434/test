package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 21/11/25
 */
@Keep
data class CompleteTaskResponse(
  @Json(name = "message") val message: String,
  @Json(name = "task") val task: CompleteTaskData,
)

@Keep
data class CompleteTaskData(
  @Json(name = "taskId") val taskId: String,
  @Json(name = "status") val status: String,
)

