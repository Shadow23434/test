package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class RegisterRequestDto(
  @Json(name = "gmail") val gmail: String,
  @Json(name = "password") val password: String,
  @Json(name = "fullName") val fullName: String,
  @Json(name = "phone") val phone: String? = null,
  @Json(name = "date") val date: String? = null,
)
