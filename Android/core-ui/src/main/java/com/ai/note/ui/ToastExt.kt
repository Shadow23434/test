package com.ai.note.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Show toast message
 */
@Composable
fun ShowToast(message: String) {
  val context = LocalContext.current
  LaunchedEffect(message) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
  }
}

/**
 * Show long toast message
 */
@Composable
fun ShowLongToast(message: String) {
  val context = LocalContext.current
  LaunchedEffect(message) {
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
  }
}

@Suppress("NOTHING_TO_INLINE")
inline fun Context.toast(text: CharSequence) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
