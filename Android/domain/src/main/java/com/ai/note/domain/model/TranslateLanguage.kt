package com.ai.note.domain.model

import android.os.Parcelable
import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Keep
@JsonClass(generateAdapter = true)
@Parcelize
data class TranslateLanguage(
  @Json(name = "code") val code: String,
  @Json(name = "language_code") val languageCode: String,
  @Json(name = "name") val name: String,
  @Json(name = "flag") val flag: String,
  val isDownloaded: Boolean = false,
  val isOfflineAvailable: Boolean = false,
  val isDownloading: Boolean = false,
) : Parcelable {

  companion object {

    const val DEFAULT_LANGUAGE_CODE_EN = "en"

    const val DEFAULT_LANGUAGE_COUNTRY_EN = "en-us"

    const val DEFAULT_LANGUAGE_NAME_EN = "English"

    const val DEFAULT_FLAG_EN = "https://flagcdn.com/w80/us.jpg"

    const val DETECT = "DETECT"

    val ENGLISH = TranslateLanguage(
      code = DEFAULT_LANGUAGE_CODE_EN,
      languageCode = DEFAULT_LANGUAGE_COUNTRY_EN,
      name = DEFAULT_LANGUAGE_NAME_EN,
      flag = DEFAULT_FLAG_EN,
    )

    fun initLanguageFrom() = ENGLISH

    fun initLanguageTo() = ENGLISH
  }
}
