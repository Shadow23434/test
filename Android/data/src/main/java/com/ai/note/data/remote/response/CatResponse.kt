package com.ai.note.data.remote.response

import com.squareup.moshi.Json

data class CatResponse(
  @Json(name = "id") val id: String,
  @Json(name = "description") val description: String,
  @Json(name = "name") val name: String,
  @Json(name = "origin") val origin: String,
  @Json(name = "image") val image: ImageCatResponse? = null,
)

data class ImageCatResponse(
  @Json(name = "id") val id: String,
  @Json(name = "url") val urlImage: String,
  @Json(name = "width") val width: Int,
  @Json(name = "height") val height: Int,
)
