package com.ai.note.data.remote.response

import androidx.annotation.Keep
import com.squareup.moshi.Json

/*
 * Created by DucHH on 23/11/25
 */
@Keep
data class EmployeeResponse(
  @Json(name = "id") val id: String,
  @Json(name = "name") val name: String,
  @Json(name = "date_of_birth") val dateOfBirth: String? = null,
  @Json(name = "platform") val platform: Int,
  @Json(name = "uid_platform") val uidPlatform: String,
  @Json(name = "user_id") val userId: String,
  @Json(name = "created_at") val createdAt: String,
  @Json(name = "updated_at") val updatedAt: String,
)
