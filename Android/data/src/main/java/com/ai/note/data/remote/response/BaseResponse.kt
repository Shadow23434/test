package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class BaseResponse<out T : Any>(
  @Json(name = "status") val status: String? = null,
  @Json(name = "message") val message: String? = null,
  @Json(name = "data") val data: T,
)
