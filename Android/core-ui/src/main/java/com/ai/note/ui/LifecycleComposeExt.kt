package com.ai.note.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Lifecycle and Flow collection utilities for Compose
 */

/**
 * Collect a flow as state with lifecycle awareness
 * This is a wrapper around the standard collectAsStateWithLifecycle for consistency
 */
@Composable
fun <T> Flow<T>.collectAsStateWithLifecycle(
  initialValue: T,
  lifecycle: Lifecycle = LocalLifecycleOwner.current.lifecycle,
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
): State<T> = collectAsStateWithLifecycle(
  initialValue = initialValue,
  lifecycle = lifecycle,
  minActiveState = minActiveState,
)

/**
 * Launch a coroutine that repeats when the lifecycle is in the specified state
 */
@Composable
fun LaunchAndRepeatOnLifecycle(
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
  block: suspend CoroutineScope.() -> Unit,
) {
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
      block()
    }
  }
}

/**
 * Launch multiple coroutines that repeat when the lifecycle is in the specified state
 */
@Composable
fun LaunchAndRepeatOnLifecycle(
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
  vararg blocks: suspend CoroutineScope.() -> Unit,
) {
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
      blocks.forEach { block ->
        launch { block() }
      }
    }
  }
}

/**
 * Collect a flow with lifecycle awareness in Compose
 */
@Composable
fun <T> Flow<T>.CollectWithLifecycle(
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
  action: suspend (value: T) -> Unit,
) {
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(this, lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
      Timber.d("Start collecting ${this@CollectWithLifecycle} with $minActiveState...")
      this@CollectWithLifecycle.collect { action(it) }
    }
  }
}

/**
 * Collect multiple flows with lifecycle awareness in Compose
 */
@Composable
fun CollectFlowsWithLifecycle(
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
  vararg flows: Pair<Flow<*>, suspend (Any?) -> Unit>,
) {
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(flows.contentHashCode(), lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
      flows.forEach { (flow, action) ->
        launch {
          @Suppress("UNCHECKED_CAST")
          flow.collect { value ->
            action(value)
          }
        }
      }
    }
  }
}

/**
 * Execute an action when the lifecycle reaches a specific state
 */
@Composable
fun OnLifecycleState(targetState: Lifecycle.State, action: suspend CoroutineScope.() -> Unit) {
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(lifecycleOwner) {
    lifecycleOwner.lifecycle.repeatOnLifecycle(targetState) {
      action()
    }
  }
}

/**
 * Execute an action when the composable enters the composition
 */
@Composable
fun OnEnterComposition(action: suspend CoroutineScope.() -> Unit) {
  LaunchedEffect(Unit) {
    action()
  }
}

/**
 * Execute an action when the composable leaves the composition
 */
@Composable
fun OnLeaveComposition(action: suspend CoroutineScope.() -> Unit) {
  DisposableEffect(Unit) {
    onDispose {
      // Note: DisposableEffect's onDispose runs synchronously
      // For suspend functions, you'd need to launch in a scope that outlives the composition
      Timber.d("Composition disposed")
    }
  }
}
