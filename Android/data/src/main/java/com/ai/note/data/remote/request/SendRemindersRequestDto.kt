package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 23/11/25
 */
@Keep
data class SendRemindersRequestDto(
  @Json(name = "userId") val userId: String,
  @Json(name = "taskIds") val taskIds: List<String>,
)

