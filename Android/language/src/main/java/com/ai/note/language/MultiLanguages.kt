package com.ai.note.language

import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import android.os.Looper
import android.text.TextUtils
import java.util.Locale

@Suppress("unused")
object MultiLanguages {
  private var sApplication: Application? = null

  var onLanguagesListener: OnLanguageListener? = null
    private set

  @JvmOverloads
  fun init(application: Application, inject: Boolean = true) {
    if (sApplication != null) {
      return
    }
    sApplication = application
    LanguagesUtils.setDefaultLocale(application)
    if (inject) {
      ActivityLanguages.inject(application)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val localeManager = application.getSystemService(
        LocaleManager::class.java,
      )
      if (localeManager != null) {
        if (isSystemLanguage(application)) {
          localeManager.applicationLocales = LocaleList.getEmptyLocaleList()
        } else {
          localeManager.applicationLocales =
            LocaleList(getAppLanguage(application))
        }
      }
    }

    Looper.myQueue().addIdleHandler {
      ConfigurationObserver.register(application)
      LocaleChangeReceiver.register(application)
      false
    }
  }

  fun attach(context: Context): Context {
    val locale = getAppLanguage(context)
    if (LanguagesUtils.getLocale(context) == locale) {
      return context
    }
    return LanguagesUtils.attachLanguages(context, locale)
  }

  @JvmOverloads
  fun updateAppLanguage(context: Context, resources: Resources? = context.resources) {
    if (resources == null) {
      return
    }
    if (LanguagesUtils.getLocale(resources.configuration) == getAppLanguage(context)) {
      return
    }
    LanguagesUtils.updateLanguages(resources, getAppLanguage(context))
  }

  fun getAppLanguage(context: Context): Locale = if (isSystemLanguage(context)) {
    getSystemLanguage(context)
  } else {
    LanguagesConfig.readAppLanguageSetting(context)
  }

  fun setAppLanguage(context: Context, newLocale: Locale): Boolean {
    LanguagesConfig.saveAppLanguageSetting(context, newLocale)
    if (LanguagesUtils.getLocale(context) == newLocale) {
      return false
    }

    val oldLocale = LanguagesUtils.getLocale(context)
    LanguagesUtils.updateLanguages(context.resources, newLocale)
    if (context !== sApplication) {
      sApplication?.let {
        LanguagesUtils.updateLanguages(it.resources, newLocale)
      }
    }

    LanguagesUtils.setDefaultLocale(context)
    onLanguagesListener?.onAppLocaleChange(oldLocale, newLocale)
    return true
  }

  fun getSystemLanguage(context: Context): Locale = LanguagesUtils.getSystemLocale(context)

  fun isSystemLanguage(context: Context): Boolean = LanguagesConfig.isSystemLanguage(context)

  fun clearAppLanguage(context: Context): Boolean {
    LanguagesConfig.clearLanguageSetting(context)
    if (sApplication == null) return false
    if (LanguagesUtils.getLocale(context) == getSystemLanguage(sApplication!!)) {
      return false
    }

    LanguagesUtils.updateLanguages(
      context.resources,
      getSystemLanguage(sApplication!!),
    )
    LanguagesUtils.setDefaultLocale(context)
    if (context !== sApplication) {
      LanguagesUtils.updateLanguages(
        sApplication!!.resources,
        getSystemLanguage(sApplication!!),
      )
    }
    return true
  }

  fun setDefaultLanguage(locale: Locale?) {
    LanguagesConfig.setDefaultLanguage(locale)
  }

  fun equalsLanguage(locale1: Locale, locale2: Locale): Boolean = TextUtils.equals(locale1.language, locale2.language)

  fun equalsCountry(locale1: Locale, locale2: Locale): Boolean = equalsLanguage(locale1, locale2) &&
    TextUtils.equals(locale1.country, locale2.country)

  fun getLanguageString(context: Context, locale: Locale, id: Int): String = generateLanguageResources(
    context,
    locale,
  ).getString(id)

  fun generateLanguageResources(context: Context, locale: Locale): Resources = LanguagesUtils.generateLanguageResources(
    context,
    locale,
  )

  fun setOnLanguageListener(listener: OnLanguageListener) {
    onLanguagesListener = listener
  }

  fun setSharedPreferencesName(name: String) {
    LanguagesConfig.setSharedPreferencesName(name)
  }
}
