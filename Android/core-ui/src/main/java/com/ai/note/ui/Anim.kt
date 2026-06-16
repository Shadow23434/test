package com.ai.note.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Bounce animation modifier for Compose
 */
fun Modifier.animBounce(): Modifier = composed {
  val infiniteTransition = rememberInfiniteTransition(label = "bounce")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.9f,
    targetValue = 1.1f,
    animationSpec = infiniteRepeatable(
      animation = tween(500, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "bounce_scale",
  )

  this.scale(scale)
}

/**
 * Shake animation modifier for Compose
 */
fun Modifier.shake(enabled: Boolean = true): Modifier = composed {
  val shakeOffset by remember { mutableFloatStateOf(0f) }
  var shouldShake by remember { mutableStateOf(false) }

  LaunchedEffect(enabled) {
    if (enabled) {
      shouldShake = true
      val shakeValues = listOf(0f, 25f, -25f, 25f, -25f, 15f, -15f, 6f, -6f, 0f)
      shakeValues.forEach { value ->
        animate(
          initialValue = shakeOffset,
          targetValue = value,
          animationSpec = tween(30),
        ) { animatedValue, _ ->
          // Update shake offset through state
        }
      }
      shouldShake = false
    }
  }

  this.graphicsLayer {
    translationX = if (shouldShake) shakeOffset else 0f
  }
}

/**
 * Like animation modifier for Compose
 */
fun Modifier.likeAnimation(enabled: Boolean = true): Modifier = composed {
  val rotation by animateFloatAsState(
    targetValue = if (enabled) 20f else 0f,
    animationSpec = keyframes {
      durationMillis = 500
      0f at 0
      20f at 125
      -20f at 250
      0f at 500
    },
    label = "like_rotation",
  )

  this.rotate(rotation)
}

/**
 * Dislike animation modifier for Compose
 */
fun Modifier.dislikeAnimation(enabled: Boolean = true): Modifier = composed {
  val rotation by animateFloatAsState(
    targetValue = if (enabled) -20f else 0f,
    animationSpec = keyframes {
      durationMillis = 500
      0f at 0
      -20f at 125
      20f at 250
      0f at 500
    },
    label = "dislike_rotation",
  )

  this.rotate(rotation)
}

/**
 * Fade in animation modifier
 */
fun Modifier.fadeIn(duration: Int = 300, enabled: Boolean = true): Modifier = composed {
  val alpha by animateFloatAsState(
    targetValue = if (enabled) 1f else 0f,
    animationSpec = tween(duration),
    label = "fade_in",
  )

  this.graphicsLayer { this.alpha = alpha }
}

/**
 * Scale animation modifier
 */
fun Modifier.scaleAnimation(scale: Float = 1.1f, enabled: Boolean = true): Modifier = composed {
  val animatedScale by animateFloatAsState(
    targetValue = if (enabled) scale else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "scale_animation",
  )

  this.scale(animatedScale)
}
