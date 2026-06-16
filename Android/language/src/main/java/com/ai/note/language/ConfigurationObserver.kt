package com.ai.note.language

import android.app.Application
import android.content.ComponentCallbacks
import android.content.res.Configuration

internal class ConfigurationObserver private constructor(private val application: Application) : ComponentCallbacks {

  override fun onConfigurationChanged(newConfig: Configuration) {
    if (MultiLanguages.isSystemLanguage(application)) {
      return
    }
    LanguagesUtils.updateConfigurationChanged(
      application,
      newConfig,
      MultiLanguages.getAppLanguage(application),
    )
  }

  override fun onLowMemory() {}

  companion object {
    fun register(application: Application) {
      val configurationObserver = ConfigurationObserver(application)
      application.registerComponentCallbacks(configurationObserver)
    }
  }
}
