package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class LoginRequestDto(
  @Json(name = "gmail") val gmail: String,
  @Json(name = "password") val password: String,
)
