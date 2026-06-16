package com.ai.note.language

import android.content.Context
import android.content.SharedPreferences
import android.text.TextUtils
import androidx.core.content.edit
import java.util.Locale
import kotlin.concurrent.Volatile

internal object LanguagesConfig {
  private const val KEY_LANGUAGE = "key_language"
  private const val KEY_COUNTRY = "key_country"

  private var sSharedPreferencesName = "language_setting"

  @Volatile
  private var sCurrentLocale: Locale? = null

  @Volatile
  private var sDefaultLocale: Locale? = null

  fun setSharedPreferencesName(name: String) {
    sSharedPreferencesName = name
  }

  private fun getSharedPreferences(context: Context): SharedPreferences = context.getSharedPreferences(
    sSharedPreferencesName,
    Context.MODE_PRIVATE,
  )

  fun readAppLanguageSetting(context: Context): Locale {
    if (sCurrentLocale != null) {
      return sCurrentLocale!!
    }

    val language =
      getSharedPreferences(context).getString(KEY_LANGUAGE, "")!!
    val country =
      getSharedPreferences(context).getString(KEY_COUNTRY, "")!!

    if (!TextUtils.isEmpty(language)) {
      sCurrentLocale = Locale(language, country)
      return sCurrentLocale!!
    }

    if (sDefaultLocale != null) {
      sCurrentLocale = sDefaultLocale
      return sCurrentLocale!!
    }

    sCurrentLocale = LanguagesUtils.getLocale(context)

    return sCurrentLocale!!
  }

  fun saveAppLanguageSetting(context: Context, locale: Locale) {
    sCurrentLocale = locale
    getSharedPreferences(context).edit {
      putString(KEY_LANGUAGE, locale.language)
        .putString(KEY_COUNTRY, locale.country)
    }
  }

  fun clearLanguageSetting(context: Context) {
    sCurrentLocale = MultiLanguages.getSystemLanguage(context)
    getSharedPreferences(context).edit {
      remove(KEY_LANGUAGE)
        .remove(KEY_COUNTRY)
    }
  }

  fun isSystemLanguage(context: Context): Boolean {
    if (sDefaultLocale != null) {
      return false
    }

    val language =
      getSharedPreferences(context).getString(KEY_LANGUAGE, "")!!
    return TextUtils.isEmpty(language)
  }

  fun setDefaultLanguage(locale: Locale?) {
    check(sCurrentLocale == null) { "Please set this before application initialization" }
    sDefaultLocale = locale
  }
}
