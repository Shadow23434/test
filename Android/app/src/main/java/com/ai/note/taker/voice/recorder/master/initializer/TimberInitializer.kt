package com.ai.note.taker.voice.recorder.master.initializer

import android.content.Context
import androidx.startup.Initializer
import com.ai.note.taker.voice.recorder.master.BuildConfig
import com.ai.note.taker.voice.recorder.master.crashlytics.CrashlyticsLoggerTree
import timber.log.Timber

class TimberInitializer : Initializer<Unit> {
  override fun create(context: Context) {
    if (BuildConfig.DEBUG) {
      Timber.plant(Timber.DebugTree())
    } else {
      Timber.plant(CrashlyticsLoggerTree())
    }
  }

  override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
