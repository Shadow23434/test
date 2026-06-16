package com.ai.note.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/**
 * Safe click modifier that prevents multiple rapid clicks
 */
fun Modifier.safeClick(enabled: Boolean = true, safeInterval: Long = 500L, onClick: () -> Unit): Modifier = composed {
  var lastClickTime by remember { mutableLongStateOf(0L) }

  this.clickable(
    enabled = enabled,
    interactionSource = remember { MutableInteractionSource() },
    indication = ripple(),
  ) {
    val currentTime = System.currentTimeMillis()
    if (currentTime - lastClickTime > safeInterval) {
      lastClickTime = currentTime
      onClick()
    }
  }
}

/**
 * Regular click modifier with ripple effect
 */
@Composable
fun Modifier.onClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = this.clickable(
  enabled = enabled,
  interactionSource = remember { MutableInteractionSource() },
  indication = ripple(),
  onClick = onClick,
)
