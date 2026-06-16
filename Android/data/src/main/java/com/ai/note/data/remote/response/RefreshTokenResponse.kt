package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class RefreshTokenResponse(
  @Json(name = "accessToken") val accessToken: String,
  @Json(name = "refreshToken") val refreshToken: String,
)

