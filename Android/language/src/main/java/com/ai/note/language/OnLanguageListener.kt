package com.ai.note.language

import java.util.Locale

interface OnLanguageListener {
  fun onAppLocaleChange(oldLocale: Locale, newLocale: Locale)

  fun onSystemLocaleChange(oldLocale: Locale, newLocale: Locale)
}
