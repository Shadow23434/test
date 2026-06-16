package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class AnalysisResponse(
  @Json(name = "analysis") val analysis: AnalysisData,
  @Json(name = "meeting") val meeting: MeetingResponse,
)

@Keep
data class AnalysisData(
  @Json(name = "summary") val summary: String? = null,
  @Json(name = "title") val title: String? = null,
)

