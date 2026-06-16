package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 17/11/25
 */
@Keep
data class MeetingListResponse(
  @Json(name = "status") val status: String,
  @Json(name = "data") val data: List<MeetingResponse>,
  @Json(name = "pagination") val pagination: PaginationResponse,
)

@Keep
data class PaginationResponse(
  @Json(name = "page") val page: Int,
  @Json(name = "pageSize") val pageSize: Int,
  @Json(name = "total") val total: Int,
)

