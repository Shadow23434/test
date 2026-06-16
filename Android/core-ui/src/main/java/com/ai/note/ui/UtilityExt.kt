package com.ai.note.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Convert dp to pixels in Compose
 */
@Composable
fun Int.dpToPx(): Float {
  val density = LocalDensity.current
  return with(density) { this@dpToPx.dp.toPx() }
}

/**
 * Convert dp to pixels in Compose
 */
@Composable
fun Float.dpToPx(): Float {
  val density = LocalDensity.current
  return with(density) { this@dpToPx.dp.toPx() }
}

/**
 * Find the Activity from a Compose Context
 */
fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
