package com.ai.note.core

import android.content.Context

/*
 * Created by DucHH on 17/11/25
 */

fun getDeviceId(context: Context): String = android.provider.Settings.Secure.getString(
  context.contentResolver,
  android.provider.Settings.Secure.ANDROID_ID,
)
