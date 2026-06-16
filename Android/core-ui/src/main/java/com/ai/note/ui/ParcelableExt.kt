package com.ai.note.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.core.content.IntentCompat
import java.io.Serializable

/**
 * https://stackoverflow.com/a/73311814/11191424
 */
inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? =
  // TODO: Use `>`, because https://issuetracker.google.com/issues/240585930#comment6
  if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
    getParcelableExtra(key, T::class.java)
  } else {
    @Suppress("DEPRECATION")
    getParcelableExtra(key)
  }

/**
 * https://stackoverflow.com/a/73311814/11191424
 */
inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? =
  // TODO: Use `>`, because https://issuetracker.google.com/issues/240585930#comment6
  if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
    getParcelable(key, T::class.java)
  } else {
    @Suppress("DEPRECATION")
    getParcelable(key)
  }

/**
 * Update for Android 13, use `getParcelableExtra` instead of `getParcelableExtra(key, T::class.java)`
 * use IntentCompat.getParcelableExtra(this, name, T::class.java)
 */
inline fun <reified T : Parcelable> Intent.parcelableExtra(name: String?): T? =
  IntentCompat.getParcelableExtra(this, name, T::class.java)

inline fun <reified T : Serializable> Intent.serializableExtra(name: String?): T? = IntentCompat.getSerializableExtra(
  this,
  name,
  T::class.java,
)
