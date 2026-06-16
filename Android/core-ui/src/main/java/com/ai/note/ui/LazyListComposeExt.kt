package com.ai.note.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

/**
 * Remember LazyListState with scroll to top functionality
 */
@Composable
fun rememberLazyListStateWithScrollToTop(): Pair<LazyListState, () -> Unit> {
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  val scrollToTop: () -> Unit = remember {
    {
      coroutineScope.launch {
        listState.animateScrollToItem(0)
      }
      Unit
    }
  }

  return listState to scrollToTop
}

/**
 * Remember scroll position across recompositions
 */
@Composable
fun rememberScrollPosition(key: String): LazyListState = rememberSaveable(key, saver = LazyListState.Saver) {
  LazyListState()
}

/**
 * Check if list is scrolled to top
 */
val LazyListState.isScrolledToTop: Boolean
  get() = firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0

/**
 * Check if list is scrolled to bottom
 */
val LazyListState.isScrolledToBottom: Boolean
  get() = layoutInfo.visibleItemsInfo.lastOrNull()?.index == layoutInfo.totalItemsCount - 1

/**
 * Get current scroll direction
 */
@Composable
fun LazyListState.isScrollingUp(): Boolean {
  var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
  var previousScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }

  return remember(this) {
    derivedStateOf {
      if (previousIndex != firstVisibleItemIndex) {
        previousIndex > firstVisibleItemIndex
      } else {
        previousScrollOffset >= firstVisibleItemScrollOffset
      }.also {
        previousIndex = firstVisibleItemIndex
        previousScrollOffset = firstVisibleItemScrollOffset
      }
    }
  }.value
}

/**
 * Detect when user scrolls to near bottom (for pagination)
 */
@Composable
fun LazyListState.OnNearBottom(threshold: Int = 5, onNearBottom: () -> Unit) {
  val shouldLoadMore by remember {
    derivedStateOf {
      val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
      lastVisibleItem?.index != null &&
        lastVisibleItem.index >= layoutInfo.totalItemsCount - threshold
    }
  }

  LaunchedEffect(shouldLoadMore) {
    if (shouldLoadMore) {
      onNearBottom()
    }
  }
}

/**
 * Auto scroll to top when new data is added at the beginning
 */
@Composable
fun LazyListState.AutoScrollToTopOnNewData(itemCount: Int, enabled: Boolean = true) {
  val previousItemCount by rememberPrevious(itemCount)

  LaunchedEffect(itemCount) {
    if (enabled &&
      previousItemCount != null &&
      itemCount > previousItemCount!! &&
      firstVisibleItemIndex == 0
    ) {
      animateScrollToItem(0)
    }
  }
}

/**
 * Remember previous value for comparison
 */
@Composable
fun <T> rememberPrevious(current: T): State<T?> {
  val ref = remember { mutableStateOf<T?>(null) }

  SideEffect {
    ref.value = current
  }

  return ref
}

/**
 * Scroll state for pull-to-refresh detection
 */
@Composable
fun LazyListState.canScrollUp(): Boolean = remember(this) {
  derivedStateOf {
    firstVisibleItemIndex > 0 || firstVisibleItemScrollOffset > 0
  }
}.value

/**
 * Observe scroll events
 */
@Composable
fun LazyListState.OnScrollEvent(
  onScrollUp: (() -> Unit)? = null,
  onScrollDown: (() -> Unit)? = null,
  onScrollToTop: (() -> Unit)? = null,
  onScrollToBottom: (() -> Unit)? = null,
) {
  val isScrollingUp = isScrollingUp()

  LaunchedEffect(isScrollingUp) {
    if (isScrollingUp) {
      onScrollUp?.invoke()
    } else {
      onScrollDown?.invoke()
    }
  }

  LaunchedEffect(isScrolledToTop) {
    if (isScrolledToTop) {
      onScrollToTop?.invoke()
    }
  }

  LaunchedEffect(isScrolledToBottom) {
    if (isScrolledToBottom) {
      onScrollToBottom?.invoke()
    }
  }
}

/**
 * Simple pagination state
 */
@Stable
class PaginationState {
  private var _isLoading by mutableStateOf(false)
  private var _hasMore by mutableStateOf(true)
  private var _page by mutableIntStateOf(1)

  val isLoading: Boolean get() = _isLoading
  val hasMore: Boolean get() = _hasMore
  val page: Int get() = _page

  fun setLoading(loading: Boolean) {
    _isLoading = loading
  }

  fun setHasMore(hasMore: Boolean) {
    _hasMore = hasMore
  }

  fun nextPage() {
    _page++
  }

  fun reset() {
    _page = 1
    _hasMore = true
    _isLoading = false
  }
}

/**
 * Remember pagination state
 */
@Composable
fun rememberPaginationState(): PaginationState = remember { PaginationState() }

/**
 * Handle pagination automatically
 */
@Composable
fun LazyListState.HandlePagination(
  paginationState: PaginationState,
  threshold: Int = 5,
  onLoadMore: suspend (page: Int) -> Unit,
) {
  val coroutineScope = rememberCoroutineScope()

  OnNearBottom(threshold = threshold) {
    if (!paginationState.isLoading && paginationState.hasMore) {
      coroutineScope.launch {
        paginationState.setLoading(true)
        try {
          onLoadMore(paginationState.page)
          paginationState.nextPage()
        } finally {
          paginationState.setLoading(false)
        }
      }
    }
  }
}
