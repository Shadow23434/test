package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class AnalyzeMeetingRequestDto(
  @Json(name = "transcript") val transcript: String,
  @Json(name = "languageCode") val languageCode: String? = null,
  @Json(name = "options") val options: Map<String, Any>? = null,
)

