package com.ai.note.domain.model

import android.os.Parcelable
import androidx.annotation.Keep
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class ListAITranslateModel(
  val item: List<AITranslateModel>,
  val totalItems: Int,
  val itemCount: Int,
  val itemsPerPage: Int,
  val totalPages: Int,
  val currentPage: Int,
) : Parcelable

@Keep
@Parcelize
@JsonClass(generateAdapter = true)
data class AITranslateModel(
  val id: Int,
  val modelId: String,
  val icon: String,
  val iconUrl: String,
  val modelType: String,
  val freeChatNumber: Int,
  val title: String,
  val description: String,
  val usedFreeChatNumber: Int = 0,
) : Parcelable {
  companion object {
    fun initExpertModel(): AITranslateModel = AITranslateModel(
      id = 0,
      modelId = "Expert",
      icon = "",
      iconUrl = "",
      modelType = "",
      freeChatNumber = 0,
      title = "",
      description = "",
    )
  }
}
