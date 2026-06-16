package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 23/11/25
 */
@Keep
data class SendRemindersResponse(
  @Json(name = "status") val status: String,
  @Json(name = "results") val results: List<ReminderResult>,
)

@Keep
data class ReminderResult(
  @Json(name = "taskId") val taskId: String,
  @Json(name = "status") val status: String,
  @Json(name = "platform") val platform: String? = null,
  @Json(name = "reason") val reason: String? = null,
  @Json(name = "error") val error: String? = null,
)

