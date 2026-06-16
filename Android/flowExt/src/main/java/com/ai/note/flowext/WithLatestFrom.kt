package com.ai.note.flowext

import com.ai.note.flowext.internal.AtomicRef
import com.ai.note.flowext.internal.INTERNAL_NULL_VALUE
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

/**
 * Merges two [Flow]s into one [Flow] by combining each value from self with the latest value from the second [Flow], if any.
 * Values emitted by self before the second [Flow] has emitted any values will be omitted.
 *
 * @param other Second [Flow]
 * @param transform A transform function to apply to each value from self combined with the latest value from the second [Flow], if any.
 */
fun <A, B, R> Flow<A>.withLatestFrom(other: Flow<B>, transform: suspend (A, B) -> R): Flow<R> = flow {
  val otherRef = AtomicRef<Any?>(null)

  try {
    coroutineScope {
      val otherCollectionJob = launch(start = CoroutineStart.UNDISPATCHED) {
        other.collect { otherRef.value = it ?: INTERNAL_NULL_VALUE }
      }

      collect { value ->
        emit(
          transform(
            value,
            INTERNAL_NULL_VALUE.unbox(otherRef.value ?: return@collect),
          ),
        )
      }
      otherCollectionJob.cancelAndJoin()
    }
  } finally {
    otherRef.value = null
  }
}

@Suppress("NOTHING_TO_INLINE")
public inline fun <A, B> Flow<A>.withLatestFrom(other: Flow<B>): Flow<Pair<A, B>> = withLatestFrom(other, ::Pair)
