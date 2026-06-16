package com.ai.note.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Generic Flow collection utilities that work with any LifecycleOwner
 * Note: For Compose, prefer using LifecycleComposeExt.kt functions instead
 */

/**
 * Collect a Flow with lifecycle awareness for any LifecycleOwner
 * @deprecated Use LifecycleComposeExt.CollectWithLifecycle() for Compose
 */
@Deprecated(
  message = "Use LifecycleComposeExt.CollectWithLifecycle() for Compose",
  replaceWith = ReplaceWith("CollectWithLifecycle(minActiveState, action)", "com.ai.note.ui.CollectWithLifecycle"),
)
inline fun <T> Flow<T>.collectIn(
  owner: LifecycleOwner,
  minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
  crossinline action: suspend (value: T) -> Unit,
): Job = owner.lifecycleScope.launch {
  owner.repeatOnLifecycle(state = minActiveState) {
    Timber.d("Start collecting $owner $minActiveState...")
    collect { action(it) }
  }
}
