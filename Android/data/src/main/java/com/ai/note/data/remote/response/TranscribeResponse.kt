package com.ai.note.data.remote.response

import com.squareup.moshi.Json

/*
 * Created by AI Assistant on 23/11/25
 */
data class TranscribeResponse(
  @Json(name = "transcript") val transcript: String,
  @Json(name = "meeting") val meeting: MeetingResponse,
)
