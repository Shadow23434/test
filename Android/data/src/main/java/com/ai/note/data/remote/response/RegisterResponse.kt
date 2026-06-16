package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class RegisterResponse(
  @Json(name = "userId") val userId: String,
  @Json(name = "gmail") val gmail: String,
  @Json(name = "fullName") val fullName: String,
  @Json(name = "phone") val phone: String?,
  @Json(name = "date") val date: String?,
  @Json(name = "createdAt") val createdAt: String,
)
