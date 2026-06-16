package com.ai.note.data.remote.request

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class RefreshTokenRequestDto(
  @Json(name = "refreshToken") val refreshToken: String,
)

