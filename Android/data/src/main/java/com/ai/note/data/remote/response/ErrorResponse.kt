package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

// Maybe change, depends on the project, BackEnd Response
@Keep
data class ErrorResponse(
  @Json(name = "message") val message: String? = null,
  @Json(name = "status_code") val statusCode: Int? = null,
  @Json(name = "error_code") val errorCode: String? = null,
)
