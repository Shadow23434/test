package com.ai.note.language

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.ai.note.language.MultiLanguages.updateAppLanguage

internal class ActivityLanguages : Application.ActivityLifecycleCallbacks {
  override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
    updateAppLanguage(activity)
    updateAppLanguage(activity.application)
  }

  override fun onActivityStarted(activity: Activity) {}

  override fun onActivityResumed(activity: Activity) {
    updateAppLanguage(activity)
    updateAppLanguage(activity.application)
  }

  override fun onActivityPaused(activity: Activity) {}

  override fun onActivityStopped(activity: Activity) {}

  override fun onActivityDestroyed(activity: Activity) {}

  override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

  companion object {
    fun inject(application: Application) {
      application.registerActivityLifecycleCallbacks(ActivityLanguages())
    }
  }
}
