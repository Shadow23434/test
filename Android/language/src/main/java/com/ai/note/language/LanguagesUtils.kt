package com.ai.note.language

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

@Suppress("deprecation")
internal object LanguagesUtils {
  fun getLocale(context: Context): Locale = getLocale(context.resources.configuration)

  fun getLocale(config: Configuration): Locale = config.locales[0]

  fun setLocale(config: Configuration, locale: Locale) {
    val localeList = LocaleList(locale)
    config.setLocales(localeList)
  }

  fun getSystemLocale(context: Context): Locale {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val localeManager = context.getSystemService(
        LocaleManager::class.java,
      )
      if (localeManager != null) {
        return localeManager.systemLocales[0]
      }
    }

    return getLocale(Resources.getSystem().configuration)
  }

  fun setDefaultLocale(context: Context) {
    val configuration = context.resources.configuration
    LocaleList.setDefault(configuration.locales)
  }

  fun attachLanguages(context: Context, locale: Locale): Context {
    var newContext = context
    val resources = newContext.resources
    val config = Configuration(resources.configuration)
    setLocale(config, locale)
    newContext = newContext.createConfigurationContext(config)
    resources.updateConfiguration(config, resources.displayMetrics)
    return newContext
  }

  fun updateLanguages(resources: Resources, locale: Locale) {
    val config = resources.configuration
    setLocale(config, locale)
    resources.updateConfiguration(config, resources.displayMetrics)
  }

  fun updateConfigurationChanged(context: Context, newConfig: Configuration?, appLanguage: Locale) {
    val config = Configuration(newConfig)
    setLocale(config, appLanguage)
    val resources = context.resources
    resources.updateConfiguration(config, resources.displayMetrics)
  }

  fun generateLanguageResources(context: Context, locale: Locale): Resources {
    val config = Configuration()
    setLocale(config, locale)
    return Resources(context.assets, context.resources.displayMetrics, config)
  }
}
