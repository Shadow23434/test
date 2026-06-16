package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 23/11/25
 */
@Keep
data class UpdateTaskResponse(
  @Json(name = "status") val status: String,
  @Json(name = "message") val message: String,
  @Json(name = "task") val task: TaskResponse,
)

