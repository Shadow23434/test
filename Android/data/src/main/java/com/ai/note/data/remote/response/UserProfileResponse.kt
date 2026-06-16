package com.ai.note.data.remote.response

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/*
 * Created by DucHH on 21/11/25
 */

@JsonClass(generateAdapter = true)
data class UserProfileResponse(
  @Json(name = "userId")
  val userId: String,
  @Json(name = "gmail")
  val gmail: String,
  @Json(name = "fullName")
  val fullName: String,
  @Json(name = "phone")
  val phone: String?,
  @Json(name = "date")
  val date: String?,
)

@JsonClass(generateAdapter = true)
data class UserProfileDataResponse(
  @Json(name = "status")
  val status: String,
  @Json(name = "data")
  val data: UserProfileResponse,
)

