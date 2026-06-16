package com.ai.note.ui

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView

/**
 * Hides the soft keyboard in Compose
 */
@Composable
fun HideKeyboard() {
  val context = LocalContext.current
  val view = LocalView.current
  val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
  imm.hideSoftInputFromWindow(view.windowToken, 0)
}

/**
 * Clears focus and hides keyboard in Compose
 */
@Composable
fun HideKeyboardAndClearFocus() {
  val focusManager = LocalFocusManager.current
  focusManager.clearFocus()
  HideKeyboard()
}

/**
 * Shows the soft keyboard in Compose
 */
@Composable
fun ShowKeyboard() {
  val context = LocalContext.current
  val view = LocalView.current
  val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
  imm.showSoftInput(view, 0)
}

/**
 * Returns true if the IME (keyboard) is currently visible
 */
@Composable
fun isKeyboardVisible(): Boolean {
  val density = LocalDensity.current
  return WindowInsets.ime.getBottom(density) > 0
}

/**
 * Returns the keyboard height in dp
 */
@Composable
fun getKeyboardHeight(): Int {
  val density = LocalDensity.current
  val imeInsets = WindowInsets.ime
  return with(density) { imeInsets.getBottom(density).toDp().value.toInt() }
}
