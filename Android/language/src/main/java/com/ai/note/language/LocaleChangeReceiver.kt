package com.ai.note.language

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import java.util.Locale
import kotlin.concurrent.Volatile

internal class LocaleChangeReceiver(private val mApplication: Application) : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    if (intent == null) {
      return
    }

    val action = intent.action ?: return

    if (Intent.ACTION_LOCALE_CHANGED != action) {
      return
    }

    sSystemLanguage?.let {
      val latestSystemLocale = MultiLanguages.getSystemLanguage(mApplication)
      if (MultiLanguages.equalsCountry(latestSystemLocale, it)) {
        return
      }
      notifySystemLocaleChange(it, latestSystemLocale)
    }
  }

  fun notifySystemLocaleChange(oldLocale: Locale, newLocale: Locale) {
    sSystemLanguage = newLocale

    if (LanguagesConfig.isSystemLanguage(mApplication)) {
      LanguagesConfig.clearLanguageSetting(mApplication)
    }

    val listener = MultiLanguages.onLanguagesListener ?: return
    listener.onSystemLocaleChange(oldLocale, newLocale)
  }

  companion object {
    @Volatile
    private var sSystemLanguage: Locale? = null

    fun register(application: Application) {
      sSystemLanguage = LanguagesUtils.getSystemLocale(application)
      val filter = IntentFilter(Intent.ACTION_LOCALE_CHANGED)
      application.registerReceiver(LocaleChangeReceiver(application), filter)
    }
  }
}
