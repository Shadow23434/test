package com.ai.note.ui

import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * System UI handling for Compose
 */

/**
 * Hide system UI (navigation bar) in Compose
 */
@Composable
fun HideSystemUI() {
  val context = LocalContext.current
  val activity = context.findActivity()

  LaunchedEffect(Unit) {
    activity?.let { act ->
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        act.window.insetsController?.let { controller ->
          controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
          controller.hide(WindowInsets.Type.navigationBars())
        }
      } else {
        @Suppress("DEPRECATION")
        act.window.decorView.systemUiVisibility =
          View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
          View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
          View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
      }
    }
  }
}

/**
 * Show system UI (navigation bar) in Compose
 */
@Composable
fun ShowSystemUI() {
  val context = LocalContext.current
  val activity = context.findActivity()

  LaunchedEffect(Unit) {
    activity?.let { act ->
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        act.window.insetsController?.let { controller ->
          controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
          controller.show(WindowInsets.Type.navigationBars())
        }
      } else {
        @Suppress("DEPRECATION")
        act.window.decorView.systemUiVisibility = (
          View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
          )
      }
    }
  }
}

/**
 * Set status bar color and appearance in Compose
 */
@Composable
fun SetStatusBarColor(color: Color, darkIcons: Boolean = false) {
  val view = LocalView.current
  val context = LocalContext.current
  val activity = context.findActivity()

  SideEffect {
    activity?.let { act ->
      act.window.statusBarColor = color.toArgb()
      WindowCompat.setDecorFitsSystemWindows(act.window, false)

      val windowInsetsController = WindowInsetsControllerCompat(act.window, view)
      windowInsetsController.isAppearanceLightStatusBars = darkIcons
    }
  }
}

/**
 * Set navigation bar color and appearance in Compose
 */
@Composable
fun SetNavigationBarColor(color: Color, darkIcons: Boolean = false) {
  val view = LocalView.current
  val context = LocalContext.current
  val activity = context.findActivity()

  SideEffect {
    activity?.let { act ->
      act.window.navigationBarColor = color.toArgb()

      val windowInsetsController = WindowInsetsControllerCompat(act.window, view)
      windowInsetsController.isAppearanceLightNavigationBars = darkIcons
    }
  }
}

/**
 * Configure edge-to-edge display in Compose
 */
@Composable
fun SetEdgeToEdge(enabled: Boolean = true) {
  val context = LocalContext.current
  val activity = context.findActivity()

  SideEffect {
    activity?.let { act ->
      WindowCompat.setDecorFitsSystemWindows(act.window, !enabled)
    }
  }
}

/**
 * Hide both status bar and navigation bar for fullscreen experience
 */
@Composable
fun EnableFullscreen() {
  val context = LocalContext.current
  val activity = context.findActivity()

  LaunchedEffect(Unit) {
    activity?.let { act ->
      val windowInsetsController = WindowCompat.getInsetsController(act.window, act.window.decorView)
      windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    }
  }
}

/**
 * Exit fullscreen mode
 */
@Composable
fun ExitFullscreen() {
  val context = LocalContext.current
  val activity = context.findActivity()

  LaunchedEffect(Unit) {
    activity?.let { act ->
      val windowInsetsController = WindowCompat.getInsetsController(act.window, act.window.decorView)
      windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
    }
  }
}
