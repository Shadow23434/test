package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 21/11/25
 */
@Keep
data class CompleteTaskRequestDto(
  @Json(name = "userId") val userId: String,
  @Json(name = "taskId") val taskId: String,
  @Json(name = "status") val status: String,
)

