package com.ai.note.ui

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Compose Pager Extensions for flow-based event handling
 */

/**
 * Emits current page whenever it changes
 */
fun PagerState.pageSelections(): Flow<Int> = snapshotFlow { currentPage }
  .distinctUntilChanged()

/**
 * Emits current scroll state:
 *  0 = Idle, 1 = Dragging, 2 = Settling
 */
fun PagerState.pageScrollStateChanges(): Flow<Int> = snapshotFlow { currentPageOffsetFraction }
  .map { offset ->
    when {
      offset == 0f -> 0 // Idle
      offset > 0f -> 1 // Dragging
      else -> 2 // Settling
    }
  }
  .distinctUntilChanged()

/**
 * Emits detailed scroll events similar to ViewPager2PageScrollEvent
 */
data class PagerScrollEvent(val page: Int, val offsetFraction: Float)

/**
 * Emits detailed scroll events for the pager
 */
fun PagerState.pageScrollEvents(): Flow<PagerScrollEvent> =
  snapshotFlow { PagerScrollEvent(currentPage, currentPageOffsetFraction) }
    .distinctUntilChanged()

/**
 * Emits true when the pager is currently being dragged
 */
fun PagerState.isDragging(): Flow<Boolean> = snapshotFlow { isScrollInProgress }
  .distinctUntilChanged()

/**
 * Emits the current page offset fraction
 */
fun PagerState.offsetFraction(): Flow<Float> = snapshotFlow { currentPageOffsetFraction }
  .distinctUntilChanged()
