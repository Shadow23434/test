package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 29/11/25
 */
@Keep
data class MarketInsightsResponse(
  @Json(name = "query") val query: String,
  @Json(name = "insights") val insights: String,
  @Json(name = "meetingId") val meetingId: String,
  @Json(name = "generatedAt") val generatedAt: String,
)
