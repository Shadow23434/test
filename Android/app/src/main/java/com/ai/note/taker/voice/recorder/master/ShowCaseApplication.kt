package com.ai.note.taker.voice.recorder.master

import android.app.Application
import android.content.Context
import com.ai.note.language.MultiLanguages
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ShowCaseApplication : Application() {

  override fun attachBaseContext(base: Context) {
    super.attachBaseContext(MultiLanguages.attach(base))
  }

  override fun onCreate() {
    super.onCreate()
    MultiLanguages.init(this)
  }
}
